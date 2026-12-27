package com.rudraja.arya

/** Typed, fail-closed bridge from an agent profile to the existing GitHub adapters. */
sealed interface AgentToolRequest {
    val action: String
    data class ReadRepositoryFile(val repository: String, val path: String, val ref: String) : AgentToolRequest {
        override val action = "read_files"
    }
    data class DispatchBuild(val repository: String, val workflowFile: String, val branch: String) : AgentToolRequest {
        override val action = "dispatch_build"
    }
}

sealed interface AgentToolResult {
    data class FileRead(val file: GitHubRepositoryFile) : AgentToolResult
    data class BuildDispatched(val receipt: GitHubBuildDispatchReceipt) : AgentToolResult
}

/**
 * Executes only concrete adapters granted to the requesting role. A task description
 * alone cannot authorize a tool. Build dispatch additionally requires explicit Owner approval.
 */
class AgentToolExecutor(
    private val repositoryAdapter: GitHubRepositoryToolAdapter,
    private val buildAdapter: GitHubActionsBuildToolAdapter
) {
    suspend fun execute(
        profile: AgentRuntimeProfile,
        request: AgentToolRequest,
        ownerApproved: Boolean = false
    ): AgentToolResult {
        check(profile.state == AgentRuntimeState.READY) {
            "Agent ${profile.agentId} is not model-ready; tool execution is blocked."
        }
        return when (request) {
            is AgentToolRequest.ReadRepositoryFile -> {
                requireGrant(profile, "repository", request.action, ownerApproved = false)
                AgentToolResult.FileRead(repositoryAdapter.readFile(request.repository, request.path, request.ref))
            }
            is AgentToolRequest.DispatchBuild -> {
                requireGrant(profile, "github-actions", request.action, ownerApproved)
                AgentToolResult.BuildDispatched(buildAdapter.dispatchBuild(
                    request.repository, request.workflowFile, request.branch, ownerApproved = ownerApproved
                ))
            }
        }
    }

    private fun requireGrant(profile: AgentRuntimeProfile, toolId: String, action: String, ownerApproved: Boolean) {
        val grant = profile.toolGrants.firstOrNull { it.toolId == toolId && action in it.allowedActions }
            ?: throw SecurityException("Agent ${profile.agentId} has no grant for $toolId/$action.")
        if (grant.requiresOwnerApproval && !ownerApproved) {
            throw SecurityException("Owner approval is required for $toolId/$action.")
        }
    }
}
