package com.rudraja.arya

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class BoundedAgentOrchestratorTest {
    private class Profiles(private val profile: AgentRuntimeProfile?) : AgentProfileRepository {
        override suspend fun find(agentId: String) = profile?.takeIf { it.agentId == agentId }
    }
    private class Dependencies(private val complete: Boolean = true) : AgentTaskDependencyChecker {
        override suspend fun areDependenciesComplete(taskIds: List<String>) = complete
    }
    private class Audit : AgentExecutionAudit {
        val started = mutableListOf<String>()
        val finished = mutableListOf<AgentExecutionResult>()
        override suspend fun recordStarted(request: AgentExecutionRequest, providerId: String, modelId: String) {
            started.add(request.taskId)
        }
        override suspend fun recordFinished(result: AgentExecutionResult) { finished.add(result) }
    }
    private class Gateway(
        private val active: AtomicInteger = AtomicInteger(),
        private val peak: AtomicInteger = AtomicInteger()
    ) : AgentModelGateway {
        override val providerId = "test-provider"
        override suspend fun execute(
            profile: AgentRuntimeProfile,
            request: AgentExecutionRequest,
            authorizedTools: List<AgentToolGrant>
        ): AgentModelResponse {
            val now = active.incrementAndGet()
            peak.updateAndGet { old -> maxOf(old, now) }
            try {
                delay(30)
                return AgentModelResponse("completed ${request.taskId}")
            } finally {
                active.decrementAndGet()
            }
        }
    }

    private fun profile(
        state: AgentRuntimeState = AgentRuntimeState.READY,
        grants: List<AgentToolGrant> = emptyList()
    ) = AgentRuntimeProfile("SP-001", "QA Specialist", "QA", "Do the assigned task",
        grants, "test-provider", "test-model", state)

    private fun request(
        tools: Set<String> = emptySet(),
        dependencies: List<String> = emptyList(),
        id: String = "task-1"
    ) = AgentExecutionRequest(id, "RUDRAJA", "SP-001", "Verify a change",
        dependencyTaskIds = dependencies, requestedToolIds = tools)

    @Test fun missingProfileBlocksWithoutCallingModel() = runBlocking {
        val audit = Audit()
        val gateway = Gateway()
        val result = BoundedAgentOrchestrator(Profiles(null), mapOf(gateway.providerId to gateway),
            Dependencies(), audit, 2).execute(request())
        assertEquals(AgentTaskState.BLOCKED, result.state)
        assertEquals("AGENT_PROFILE_NOT_FOUND", result.errorCode)
        assertTrue(audit.started.isEmpty())
    }

    @Test fun unapprovedToolRequestIsDenied() = runBlocking {
        val audit = Audit()
        val gateway = Gateway()
        val result = BoundedAgentOrchestrator(Profiles(profile()), mapOf(gateway.providerId to gateway),
            Dependencies(), audit, 2).execute(request(tools = setOf("github.write")))
        assertEquals(AgentTaskState.BLOCKED, result.state)
        assertEquals("TOOL_ACCESS_DENIED", result.errorCode)
    }

    @Test fun ownerApprovalRequiredToolFailsClosedBeforeModelCall() = runBlocking {
        val audit = Audit()
        val gateway = Gateway()
        val protectedGrant = AgentToolGrant("github.write", setOf("create-pull-request"), requiresOwnerApproval = true)
        val result = BoundedAgentOrchestrator(Profiles(profile(grants = listOf(protectedGrant))),
            mapOf(gateway.providerId to gateway), Dependencies(), audit, 1)
            .execute(request(tools = setOf("github.write")))
        assertEquals(AgentTaskState.BLOCKED, result.state)
        assertEquals("OWNER_APPROVAL_REQUIRED", result.errorCode)
        assertTrue(audit.started.isEmpty())
    }

    @Test fun incompleteDependenciesBlockExecution() = runBlocking {
        val audit = Audit()
        val gateway = Gateway()
        val result = BoundedAgentOrchestrator(Profiles(profile()), mapOf(gateway.providerId to gateway),
            Dependencies(false), audit, 2).execute(request(dependencies = listOf("prior-task")))
        assertEquals("DEPENDENCIES_INCOMPLETE", result.errorCode)
        assertTrue(audit.started.isEmpty())
    }

    @Test fun batchExecutionHonoursParallelLimit() = runBlocking {
        val audit = Audit()
        val active = AtomicInteger()
        val peak = AtomicInteger()
        val gateway = Gateway(active, peak)
        val orchestrator = BoundedAgentOrchestrator(Profiles(profile()),
            mapOf(gateway.providerId to gateway), Dependencies(), audit, 2)
        val results = orchestrator.executeBatch((1..8).map { request(id = "task-$it") })
        assertEquals(8, results.size)
        assertTrue(results.all { it.state == AgentTaskState.COMPLETED })
        assertTrue("peak parallelism was ${peak.get()}", peak.get() <= 2)
        assertTrue(peak.get() >= 2)
        assertEquals(8, audit.started.size)
        assertEquals(8, audit.finished.size)
    }
    @Test fun protectedToolRunsOnlyAfterExactOwnerApprovalIsConsumed() = runBlocking {
        val audit = Audit()
        val gateway = Gateway()
        val grant = AgentToolGrant("github.write", setOf("create-pull-request"), requiresOwnerApproval = true)
        var consumed = false
        val approvals = object : AgentOwnerApprovalRepository {
            override suspend fun consumeApproval(taskId: String, agentId: String, requested: AgentToolGrant): Boolean {
                assertEquals("task-approved", taskId)
                assertEquals("SP-001", agentId)
                assertEquals(grant, requested)
                if (consumed) return false
                consumed = true
                return true
            }
        }
        val result = BoundedAgentOrchestrator(
            Profiles(profile(grants = listOf(grant))),
            mapOf(gateway.providerId to gateway),
            Dependencies(), audit, 1,
            ownerApprovals = approvals
        ).execute(request(tools = setOf("github.write"), id = "task-approved"))
        assertEquals(AgentTaskState.COMPLETED, result.state)
        assertTrue(consumed)
        assertEquals(1, audit.started.size)
    }

}
