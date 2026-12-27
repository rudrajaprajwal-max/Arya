package com.rudraja.arya

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/** Runtime contracts. No fake model is provided; missing providers fail closed. */
enum class AgentRuntimeState { ROLE_DEFINED, NOT_CONFIGURED, READY, RUNNING, BLOCKED, FAILED, COMPLETED }
enum class AgentTaskState { QUEUED, RUNNING, BLOCKED, FAILED, COMPLETED }

data class AgentToolGrant(
    val toolId: String,
    val allowedActions: Set<String>,
    val requiresOwnerApproval: Boolean = false
)

data class AgentRuntimeProfile(
    val agentId: String,
    val roleName: String,
    val department: String,
    val systemInstructions: String,
    val toolGrants: List<AgentToolGrant>,
    val providerId: String?,
    val modelId: String?,
    val state: AgentRuntimeState
)

data class AgentExecutionRequest(
    val taskId: String,
    val projectId: String,
    val assignedAgentId: String,
    val instruction: String,
    val context: String = "",
    val dependencyTaskIds: List<String> = emptyList(),
    val requestedToolIds: Set<String> = emptySet(),
    val maxCompletionTokens: Int = 1200
)

data class AgentExecutionEvidence(val kind: String, val reference: String, val description: String)

data class AgentExecutionResult(
    val taskId: String,
    val agentId: String,
    val state: AgentTaskState,
    val summary: String,
    val evidence: List<AgentExecutionEvidence>,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val startedAtEpochMillis: Long,
    val finishedAtEpochMillis: Long
)

interface AgentModelGateway {
    val providerId: String
    suspend fun execute(
        profile: AgentRuntimeProfile,
        request: AgentExecutionRequest,
        authorizedTools: List<AgentToolGrant>
    ): AgentModelResponse
}

data class AgentModelResponse(val summary: String, val evidence: List<AgentExecutionEvidence> = emptyList(), val promptTokens: Int? = null, val completionTokens: Int? = null)
interface AgentProfileRepository { suspend fun find(agentId: String): AgentRuntimeProfile? }
interface AgentTaskDependencyChecker { suspend fun areDependenciesComplete(taskIds: List<String>): Boolean }
interface AgentOwnerApprovalRepository {
    /** Atomically consumes one unexpired Owner approval for this exact task, agent, tool and action set. */
    suspend fun consumeApproval(taskId: String, agentId: String, grant: AgentToolGrant): Boolean
}
interface AgentExecutionAudit {
    suspend fun recordStarted(request: AgentExecutionRequest, providerId: String, modelId: String)
    suspend fun recordFinished(result: AgentExecutionResult)
}

/** Bounded parallel coordinator for real, explicitly configured model gateways. */
class BoundedAgentOrchestrator(
    private val profiles: AgentProfileRepository,
    private val gateways: Map<String, AgentModelGateway>,
    private val dependencies: AgentTaskDependencyChecker,
    private val audit: AgentExecutionAudit,
    maxParallelAgents: Int,
    private val clock: () -> Long = System::currentTimeMillis,
    private val coroutineContext: CoroutineContext = EmptyCoroutineContext,
    private val ownerApprovals: AgentOwnerApprovalRepository? = null
) {
    private val permits = Semaphore(maxParallelAgents.coerceAtLeast(1))

    suspend fun execute(request: AgentExecutionRequest): AgentExecutionResult =
        withContext(coroutineContext) {
            permits.withPermit {
                val started = clock()
                val profile = profiles.find(request.assignedAgentId)
                if (profile == null) return@withPermit failure(request, started, "AGENT_PROFILE_NOT_FOUND",
                    "No registered profile exists for ${request.assignedAgentId}.")
                if (profile.state != AgentRuntimeState.READY) return@withPermit failure(request, started,
                    "AGENT_RUNTIME_NOT_READY", "Agent ${profile.agentId} is ${profile.state}; execution was not started.")
                if (profile.providerId.isNullOrBlank() || profile.modelId.isNullOrBlank()) {
                    return@withPermit failure(request, started, "MODEL_NOT_CONFIGURED",
                        "A real model provider and model ID must be configured.")
                }
                val gateway = gateways[profile.providerId]
                    ?: return@withPermit failure(request, started, "PROVIDER_UNAVAILABLE",
                        "No connected gateway exists for provider ${profile.providerId}.")
                if (gateway.providerId != profile.providerId) return@withPermit failure(request, started,
                    "PROVIDER_MISMATCH", "Configured gateway does not match the agent profile provider.")
                if (!dependencies.areDependenciesComplete(request.dependencyTaskIds)) {
                    return@withPermit failure(request, started, "DEPENDENCIES_INCOMPLETE",
                        "One or more prerequisite tasks are not completed.")
                }
                val grants = profile.toolGrants.filter { it.toolId in request.requestedToolIds }
                val denied = request.requestedToolIds - grants.map { it.toolId }.toSet()
                if (denied.isNotEmpty()) return@withPermit failure(request, started, "TOOL_ACCESS_DENIED",
                    "Requested tools are not granted: ${denied.sorted().joinToString()}")
                // Protected grants require a current, exact, single-use approval.
                // A missing repository or approval fails closed.
                val approvalRequired = grants.filter { it.requiresOwnerApproval }
                for (grant in approvalRequired) {
                    val approved = ownerApprovals?.consumeApproval(request.taskId, profile.agentId, grant) == true
                    if (!approved) return@withPermit failure(request, started,
                        "OWNER_APPROVAL_REQUIRED",
                        "A current, unused Owner approval is required for ${grant.toolId} and its exact action set.")
                }
                try {
                    audit.recordStarted(request, gateway.providerId, profile.modelId)
                    val response = gateway.execute(profile, request, grants)
                    val result = AgentExecutionResult(request.taskId, profile.agentId, AgentTaskState.COMPLETED,
                        response.summary, response.evidence, startedAtEpochMillis = started,
                        finishedAtEpochMillis = clock())
                    audit.recordFinished(result)
                    result
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    val result = AgentExecutionResult(request.taskId, profile.agentId, AgentTaskState.FAILED,
                        "Agent execution failed.", emptyList(), "MODEL_EXECUTION_FAILED",
                        error.message ?: error::class.java.simpleName, started, clock())
                    audit.recordFinished(result)
                    result
                }
            }
        }

    suspend fun executeBatch(requests: List<AgentExecutionRequest>): List<AgentExecutionResult> =
        coroutineScope { requests.map { request -> async { execute(request) } }.awaitAll() }

    private fun failure(request: AgentExecutionRequest, started: Long, code: String, message: String) =
        AgentExecutionResult(request.taskId, request.assignedAgentId, AgentTaskState.BLOCKED,
            message, emptyList(), code, message, started, clock())
}
