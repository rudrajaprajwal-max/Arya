package com.rudraja.arya

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Base64

data class GitHubApiResponse(val statusCode: Int, val body: String)
fun interface GitHubHttpTransport {
    fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse
}
fun interface GitHubTokenSource { fun token(): String }

data class GitHubRepositoryFile(
    val repository: String, val path: String, val branchOrRef: String, val sha: String, val content: String
)
data class GitHubWriteReceipt(
    val repository: String, val path: String, val branch: String, val commitSha: String, val contentSha: String
)

/** Owner-gated GitHub contents adapter. No writes occur without explicit approval. */
class GitHubRepositoryToolAdapter(
    private val tokenSource: GitHubTokenSource,
    private val transport: GitHubHttpTransport = UrlConnectionGitHubTransport
) {
    constructor(config: AgentProviderConfig, transport: GitHubHttpTransport = UrlConnectionGitHubTransport) :
        this(GitHubTokenSource { config.githubToken() }, transport)

    suspend fun readFile(repository: String, path: String, ref: String): GitHubRepositoryFile =
        withContext(Dispatchers.IO) {
            val repo = validateRepository(repository)
            require(path.isNotBlank() && !path.startsWith("/") && !path.split("/").contains("..")) {
                "Repository file path is invalid."
            }
            require(ref.isNotBlank()) { "A branch, tag or commit ref is required." }
            val encodedPath = path.split("/").joinToString("/") { encodeSegment(it) }
            val response = request("GET", "/repos/$repo/contents/$encodedPath?ref=${encodeSegment(ref)}", null)
            requireSuccess(response, setOf(200))
            val json = JSONObject(response.body)
            val encoded = json.optString("content").replace("\n", "").replace("\r", "")
            val decoded = try {
                String(Base64.getMimeDecoder().decode(encoded), StandardCharsets.UTF_8)
            } catch (error: IllegalArgumentException) {
                throw IllegalStateException("GitHub returned file content that could not be decoded.")
            }
            GitHubRepositoryFile(repo, path, ref, json.getString("sha"), decoded)
        }

    suspend fun createBranch(repository: String, branch: String, baseCommitSha: String, ownerApproved: Boolean): String =
        withContext(Dispatchers.IO) {
            require(ownerApproved) { "Owner approval is required before creating a Git branch." }
            val repo = validateRepository(repository)
            requireValidBranch(branch)
            require(baseCommitSha.matches(Regex("[0-9a-fA-F]{40}"))) { "Base commit SHA is invalid." }
            val body = JSONObject().put("ref", "refs/heads/$branch").put("sha", baseCommitSha).toString()
            val response = request("POST", "/repos/$repo/git/refs", body)
            requireSuccess(response, setOf(201))
            JSONObject(response.body).getString("ref").removePrefix("refs/heads/")
        }

    suspend fun updateFile(
        repository: String, path: String, branch: String, commitMessage: String,
        newContent: String, existingFileSha: String, ownerApproved: Boolean
    ): GitHubWriteReceipt = withContext(Dispatchers.IO) {
        require(ownerApproved) { "Owner approval is required before writing repository files." }
        val repo = validateRepository(repository)
        require(path.isNotBlank() && !path.startsWith("/") && !path.split("/").contains("..")) {
            "Repository file path is invalid."
        }
        requireValidBranch(branch)
        require(commitMessage.isNotBlank()) { "A commit message is required." }
        require(existingFileSha.matches(Regex("[0-9a-fA-F]{40}"))) {
            "Existing file SHA is required to prevent overwriting concurrent changes."
        }
        val encodedPath = path.split("/").joinToString("/") { encodeSegment(it) }
        val encodedContent = Base64.getEncoder().encodeToString(newContent.toByteArray(StandardCharsets.UTF_8))
        val body = JSONObject().put("message", commitMessage).put("content", encodedContent)
            .put("sha", existingFileSha).put("branch", branch).toString()
        val response = request("PUT", "/repos/$repo/contents/$encodedPath", body)
        requireSuccess(response, setOf(200, 201))
        val json = JSONObject(response.body)
        val commit = json.getJSONObject("commit")
        val file = json.getJSONObject("content")
        GitHubWriteReceipt(repo, path, branch, commit.getString("sha"), file.getString("sha"))
    }

    private fun request(method: String, route: String, body: String?): GitHubApiResponse {
        val token = tokenSource.token()
        require(token.isNotBlank()) { "GitHub token is not configured in RUDRAJA settings." }
        return transport.execute("https://api.github.com$route", method, mapOf(
            "Authorization" to "Bearer $token",
            "Accept" to "application/vnd.github+json",
            "X-GitHub-Api-Version" to "2022-11-28",
            "User-Agent" to "RUDRAJA-Android"
        ), body)
    }

    private fun requireSuccess(response: GitHubApiResponse, accepted: Set<Int>) {
        if (response.statusCode !in accepted) {
            val message = runCatching { JSONObject(response.body).optString("message") }.getOrNull()
                ?.takeIf { it.isNotBlank() } ?: "GitHub request failed."
            throw IllegalStateException("GitHub API HTTP ${response.statusCode}: ${message.take(300)}")
        }
    }

    private fun validateRepository(value: String): String {
        require(value.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) {
            "Repository must use owner/repository format."
        }
        return value
    }

    private fun requireValidBranch(value: String) {
        require(value.isNotBlank() && value.length <= 200 &&
            !value.startsWith("/") && !value.endsWith("/") && !value.contains("..") &&
            !value.contains(" ") && !value.contains("~") && !value.contains("^") &&
            !value.contains(":") && !value.contains("?") && !value.contains("*") &&
            !value.contains("[") && !value.contains("\\") && !value.endsWith(".lock")) {
            "Git branch name is invalid."
        }
    }

    private fun encodeSegment(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
}

private object UrlConnectionGitHubTransport : GitHubHttpTransport {
    override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 30_000
            headers.forEach { (key, value) -> setRequestProperty(key, value) }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (body != null) connection.outputStream.use {
                it.write(body.toByteArray(StandardCharsets.UTF_8))
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            GitHubApiResponse(status, responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
