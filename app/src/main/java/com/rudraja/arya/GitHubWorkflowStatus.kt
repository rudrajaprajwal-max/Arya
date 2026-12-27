package com.rudraja.arya

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubWorkflowRun(
    val id: Long, val name: String, val branch: String, val commit: String,
    val status: String, val conclusion: String?, val htmlUrl: String
)

/** Read-only public GitHub Actions adapter. No dispatch, write, or secret access. */
class GitHubWorkflowStatusAdapter(
    private val owner: String = "rudrajaprajwal-max",
    private val repository: String = "Arya",
    private val connectTimeoutMillis: Int = 10_000,
    private val readTimeoutMillis: Int = 20_000
) {
    suspend fun latestRuns(limit: Int = 10): List<GitHubWorkflowRun> = withContext(Dispatchers.IO) {
        require(limit in 1..30) { "Run limit must be between 1 and 30." }
        val endpoint = "https://api.github.com/repos/$owner/$repository/actions/runs?per_page=$limit"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "RUDRAJA-Android-Workflow-Status")
        }
        try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val payload = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(statusCode in 200..299) { "GitHub Actions status request failed: HTTP $statusCode ${payload.take(400)}" }
            val runs = JSONObject(payload).optJSONArray("workflow_runs")
                ?: error("GitHub response did not contain workflow_runs.")
            (0 until runs.length()).map { index ->
                val item = runs.getJSONObject(index)
                GitHubWorkflowRun(
                    id = item.optLong("id"), name = item.optString("name"),
                    branch = item.optString("head_branch"), commit = item.optString("head_sha").take(7),
                    status = item.optString("status"),
                    conclusion = item.optString("conclusion").takeIf { it.isNotBlank() && it != "null" },
                    htmlUrl = item.optString("html_url")
                )
            }
        } finally { connection.disconnect() }
    }
}

/** Workflow dispatch is deliberately fail-closed until authenticated Owner approval is wired. */
class GitHubActionsControlAdapter(
    private val config: AgentProviderConfig,
    private val owner: String = "rudrajaprajwal-max",
    private val repository: String = "Arya",
    private val branch: String = "feature/arya-life-journey-nexus-v1",
    private val connectTimeoutMillis: Int = 10_000,
    private val readTimeoutMillis: Int = 20_000
) {
    suspend fun dispatchBuild(): Boolean = blockedUntilOwnerAuthentication()
    suspend fun dispatchEmulatorSmoke(): Boolean = blockedUntilOwnerAuthentication()

    private fun blockedUntilOwnerAuthentication(): Boolean = throw SecurityException("Protected workflow dispatch is disabled until authenticated Owner approval is implemented and audited.")

    @Suppress("unused")
    private suspend fun dispatch(workflowFile: String): Boolean = withContext(Dispatchers.IO) {
        check(config.hasGitHubToken()) { "GitHub Actions token is not configured in RUDRAJA settings." }
        require(workflowFile == "build-apk.yml" || workflowFile == "visual-smoke.yml") {
            "Workflow is not on the approved dispatch allowlist."
        }
        val endpoint = "https://api.github.com/repos/$owner/$repository/actions/workflows/$workflowFile/dispatches"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            doOutput = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Authorization", "Bearer ${config.githubToken()}")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("User-Agent", "RUDRAJA-Android-Owner-Approved-Workflow")
        }
        try {
            connection.outputStream.use {
                it.write(JSONObject().put("ref", branch).toString().toByteArray(Charsets.UTF_8))
            }
            val statusCode = connection.responseCode
            val response = (if (statusCode in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(statusCode == 204) {
                "GitHub workflow dispatch failed: HTTP $statusCode ${response.take(500)}. Check Actions:write permission and workflow_dispatch."
            }
            true
        } finally { connection.disconnect() }
    }
}
