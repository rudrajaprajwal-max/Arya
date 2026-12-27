package com.rudraja.arya

/** Result ties the model's analysis to the exact repository file version it inspected. */
data class GitHubRepositoryAnalysisResult(
    val source: GitHubRepositoryFile,
    val modelResponse: AgentModelResponse
)

/**
 * Read-only tool-to-agent bridge. The repository adapter fetches a pinned ref and the
 * model receives the content plus the returned Git blob SHA as traceable evidence.
 */
class GitHubRepositoryAnalysisService(
    private val repositoryAdapter: GitHubRepositoryToolAdapter,
    private val modelGateway: AgentModelGateway
) {
    suspend fun analyze(
        profile: AgentRuntimeProfile,
        taskId: String,
        projectId: String,
        instruction: String,
        repository: String,
        path: String,
        ref: String,
        maxContextCharacters: Int = 12_000
    ): GitHubRepositoryAnalysisResult {
        require(taskId.isNotBlank() && projectId.isNotBlank() && instruction.isNotBlank()) {
            "Task identity and instruction are required."
        }
        require(maxContextCharacters in 1..100_000) { "Repository context limit is invalid." }
        require(profile.state == AgentRuntimeState.READY) { "Agent profile is not ready." }
        val file = repositoryAdapter.readFile(repository, path, ref)
        val request = AgentExecutionRequest(
            taskId = taskId,
            projectId = projectId,
            assignedAgentId = profile.agentId,
            instruction = instruction,
            context = buildString {
                append("Owner-approved read-only GitHub source.\n")
                append("Repository: ${file.repository}\n")
                append("Path: ${file.path}\n")
                append("Ref: ${file.branchOrRef}\n")
                append("Git blob SHA: ${file.sha}\n\n")
                append("File content (limited to ${maxContextCharacters} characters):\n")
                append(file.content.take(maxContextCharacters))
            }
        )
        val response = modelGateway.execute(profile, request, emptyList())
        return GitHubRepositoryAnalysisResult(file, response)
    }
}
