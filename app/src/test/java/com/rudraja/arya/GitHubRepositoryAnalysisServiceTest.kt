package com.rudraja.arya

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Base64

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GitHubRepositoryAnalysisServiceTest {
    private class FakeTransport(private val response: GitHubApiResponse) : GitHubHttpTransport {
        var called = false
        override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
            called = true
            assertEquals("GET", method)
            assertTrue(url.contains("/repos/owner/repo/contents/app/Main.kt?ref=main"))
            return response
        }
    }

    private class CapturingGateway : AgentModelGateway {
        override val providerId = "test-provider"
        var captured: AgentExecutionRequest? = null
        override suspend fun execute(
            profile: AgentRuntimeProfile,
            request: AgentExecutionRequest,
            authorizedTools: List<AgentToolGrant>
        ): AgentModelResponse {
            captured = request
            assertTrue(authorizedTools.isEmpty())
            return AgentModelResponse("Reviewed Kotlin source", emptyList(), 123, 45)
        }
    }

    private fun profile() = AgentRuntimeProfile(
        agentId = "android-developer",
        roleName = "Android Developer",
        department = "Android Development",
        systemInstructions = "Review source accurately.",
        toolGrants = emptyList(),
        providerId = "test-provider",
        modelId = "test-model",
        state = AgentRuntimeState.READY
    )

    @Test fun readsPinnedFileAndSuppliesBlobShaToModelAnalysis() = runBlocking {
        val source = "fun main() = println(\"RUDRAJA\")"
        val encoded = Base64.getEncoder().encodeToString(source.toByteArray())
        val transport = FakeTransport(GitHubApiResponse(200,
            """{"name":"Main.kt","path":"app/Main.kt","sha":"0123456789012345678901234567890123456789","content":"$encoded","encoding":"base64"}"""))
        val gateway = CapturingGateway()
        val service = GitHubRepositoryAnalysisService(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "test-token" }, transport),
            gateway
        )

        val result = service.analyze(profile(), "task-1", "RUDRAJA", "Review this file",
            "owner/repo", "app/Main.kt", "main")

        assertTrue(transport.called)
        assertEquals("0123456789012345678901234567890123456789", result.source.sha)
        assertEquals("Reviewed Kotlin source", result.modelResponse.summary)
        assertTrue(gateway.captured!!.context.contains(source))
        assertTrue(gateway.captured!!.context.contains(result.source.sha))
        assertEquals("task-1", gateway.captured!!.taskId)
    }

    @Test fun limitsRepositoryContentBeforeSendingToModel() = runBlocking {
        val source = "1234567890"
        val encoded = Base64.getEncoder().encodeToString(source.toByteArray())
        val transport = FakeTransport(GitHubApiResponse(200,
            """{"name":"Main.kt","path":"app/Main.kt","sha":"0123456789012345678901234567890123456789","content":"$encoded","encoding":"base64"}"""))
        val gateway = CapturingGateway()
        val service = GitHubRepositoryAnalysisService(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "test-token" }, transport),
            gateway
        )

        service.analyze(profile(), "task-2", "RUDRAJA", "Review", "owner/repo", "app/Main.kt", "main", 4)

        assertTrue(gateway.captured!!.context.contains("1234"))
        assertFalse(gateway.captured!!.context.contains("1234567890"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun refusesToRunWithUnreadyAgentProfile(): Unit = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(200, "{}"))
        val service = GitHubRepositoryAnalysisService(
            GitHubRepositoryToolAdapter(GitHubTokenSource { "test-token" }, transport),
            CapturingGateway()
        )
        service.analyze(profile().copy(state = AgentRuntimeState.NOT_CONFIGURED),
            "task-3", "RUDRAJA", "Review", "owner/repo", "app/Main.kt", "main")
    }
}
