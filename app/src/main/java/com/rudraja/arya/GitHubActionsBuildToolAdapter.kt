package com.rudraja.arya

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class GitHubActionsBuildRun(
    val runId: Long,
    val runNumber: Long,
    val status: String,
    val conclusion: String?,
    val htmlUrl: String,
    val headSha: String,
    val createdAt: String
)

data class GitHubBuildDispatchReceipt(
    val repository: String,
    val workflowFile: String,
    val branch: String,
    val accepted: Boolean
)

/**
 * Dispatches the repository's real GitHub Actions build workflow and reads its run status.
 * Dispatch is owner-gated; this adapter never marks a build successful before GitHub reports success.
 */
class GitHubActionsBuildToolAdapter(
    private val tokenSource: GitHubTokenSource,
    private val transport: GitHubHttpTransport = GitHubActionsDefaultTransport
) {
    constructor(config: AgentProviderConfig, transport: GitHubHttpTransport = GitHubActionsDefaultTransport) :
        this(GitHubTokenSource { config.githubToken() }, transport)

    suspend fun dispatchBuild(
        repository: String,
        workflowFile: String,
        branch: String,
        ownerApproved: Boolean
    ): GitHubBuildDispatchReceipt = withContext(Dispatchers.IO) {
        require(ownerApproved) { "Owner approval is required before starting a GitHub Actions build." }
        val repo = validateRepository(repository)
        require(workflowFile.matches(Regex("[A-Za-z0-9_.-]+\\.(yml|yaml)"))) {
            "Workflow must be a repository workflow file name."
        }
        requireValidBranch(branch)
        val body = JSONObject().put("ref", branch).toString()
        val response = request("POST", "/repos/$repo/actions/workflows/$workflowFile/dispatches", body)
        check(response.statusCode == 204) {
            "GitHub workflow dispatch failed with HTTP ${response.statusCode}."
        }
        GitHubBuildDispatchReceipt(repo, workflowFile, branch, accepted = true)
    }

    suspend fun findRun(
        repository: String,
        workflowFile: String,
        branch: String,
        expectedHeadSha: String
    ): GitHubActionsBuildRun? = withContext(Dispatchers.IO) {
        val repo = validateRepository(repository)
        require(workflowFile.matches(Regex("[A-Za-z0-9_.-]+\\.(yml|yaml)"))) {
            "Workflow must be a repository workflow file name."
        }
        requireValidBranch(branch)
        require(expectedHeadSha.matches(Regex("[0-9a-fA-F]{40}"))) { "Expected head SHA is invalid." }
        val route = "/repos/$repo/actions/workflows/$workflowFile/runs?branch=${encode(branch)}&event=workflow_dispatch&per_page=20"
        val response = request("GET", route, null)
        check(response.statusCode == 200) { "Could not read GitHub Actions run status (HTTP ${response.statusCode})." }
        val runs = JSONObject(response.body).optJSONArray("workflow_runs") ?: return@withContext null
        (0 until runs.length()).map { runs.getJSONObject(it) }
            .filter { it.optString("head_sha").equals(expectedHeadSha, ignoreCase = true) }
            .maxByOrNull { it.optString("created_at") }
            ?.let { run ->
                GitHubActionsBuildRun(
                    runId = run.getLong("id"),
                    runNumber = run.getLong("run_number"),
                    status = run.optString("status"),
                    conclusion = run.optString("conclusion").takeIf { it.isNotBlank() && it != "null" },
                    htmlUrl = run.optString("html_url"),
                    headSha = run.optString("head_sha"),
                    createdAt = run.optString("created_at")
                )
            }
    }

    private fun request(method: String, route: String, body: String?): GitHubApiResponse {
        val token = tokenSource.token()
        require(token.isNotBlank()) { "GitHub token is not configured in RUDRAJA settings." }
        return transport.execute(method, "https://api.github.com$route", mapOf(
            "Authorization" to "Bearer $token",
            "Accept" to "application/vnd.github+json",
            "X-GitHub-Api-Version" to "2022-11-28",
            "User-Agent" to "RUDRAJA-Android"
        ), body)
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

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
}

private object GitHubActionsDefaultTransport : GitHubHttpTransport {
    override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
        val connection = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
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
            if (body != null) connection.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            GitHubApiResponse(status, responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
