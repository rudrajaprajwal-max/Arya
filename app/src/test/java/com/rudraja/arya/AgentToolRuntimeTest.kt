package com.rudraja.arya

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolRuntimeTest {
    private class FakeTransport(var response: GitHubApiResponse) : GitHubHttpTransport {
        var calls = 0
        var method = ""
        var url = ""
        override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
            calls++
            this.method = method
            this.url = url
            return response
        }
    }

    private fun profile(grants: List<AgentToolGrant>, state: AgentRuntimeState = AgentRuntimeState.READY) =
        AgentRuntimeProfile("qa-engineer", "QA Engineer", "Quality Engineering", "Test real behavior.",
            grants, "openai-compatible", "test-model", state)

    @Test fun buildDispatchRequiresAgentGrantAndOwnerApproval() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(204, ""))
        val executor = AgentToolExecutor(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "token" }, transport),
            GitHubActionsBuildToolAdapter(GitHubTokenSource { "token" }, transport)
        )
        val request = AgentToolRequest.DispatchBuild("owner/repo", "build-apk.yml", "feature/test")
        try {
            executor.execute(profile(emptyList()), request, ownerApproved = true)
            throw AssertionError("Expected missing tool grant to fail")
        } catch (_: SecurityException) { }
        assertEquals(0, transport.calls)
    }

    @Test fun buildDispatchRequiresOwnerApprovalEvenWhenAgentHasGrant() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(204, ""))
        val executor = AgentToolExecutor(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "token" }, transport),
            GitHubActionsBuildToolAdapter(GitHubTokenSource { "token" }, transport)
        )
        val request = AgentToolRequest.DispatchBuild("owner/repo", "build-apk.yml", "feature/test")
        try {
            executor.execute(profile(listOf(AgentToolGrant("github-actions", setOf("dispatch_build"), true))), request)
            throw AssertionError("Expected Owner approval requirement")
        } catch (_: SecurityException) { }
        assertEquals(0, transport.calls)
    }

    @Test fun ownerApprovedBuildDispatchCallsRealWorkflowEndpoint() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(204, ""))
        val executor = AgentToolExecutor(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "token" }, transport),
            GitHubActionsBuildToolAdapter(GitHubTokenSource { "token" }, transport)
        )
        val request = AgentToolRequest.DispatchBuild("owner/repo", "build-apk.yml", "feature/test")
        val result = executor.execute(
            profile(listOf(AgentToolGrant("github-actions", setOf("dispatch_build"), true))),
            request, ownerApproved = true
        )
        assertTrue(result is AgentToolResult.BuildDispatched)
        assertEquals(1, transport.calls)
        assertEquals("POST", transport.method)
        assertTrue(transport.url.endsWith("/repos/owner/repo/actions/workflows/build-apk.yml/dispatches"))
    }

    @Test fun nonReadyAgentCannotExecuteAnyTool() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(204, ""))
        val executor = AgentToolExecutor(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "token" }, transport),
            GitHubActionsBuildToolAdapter(GitHubTokenSource { "token" }, transport)
        )
        try {
            executor.execute(profile(listOf(AgentToolGrant("github-actions", setOf("dispatch_build"), true)),
                AgentRuntimeState.NOT_CONFIGURED),
                AgentToolRequest.DispatchBuild("owner/repo", "build-apk.yml", "feature/test"), true)
            throw AssertionError("Expected non-ready agent to fail")
        } catch (_: IllegalStateException) { }
        assertEquals(0, transport.calls)
    }
}
