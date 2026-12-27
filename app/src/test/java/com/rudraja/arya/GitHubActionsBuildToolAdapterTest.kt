package com.rudraja.arya

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.runner.RunWith

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GitHubActionsBuildToolAdapterTest {
    private class FakeTransport(
        private val responses: MutableList<GitHubApiResponse>
    ) : GitHubHttpTransport {
        val calls = mutableListOf<Triple<String, String, String?>>()
        override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
            calls += Triple(method, url, body)
            return responses.removeAt(0)
        }
    }

    private val token = GitHubTokenSource { "test-token" }
    private val sha = "0123456789012345678901234567890123456789"

    @Test fun dispatchRequiresOwnerApprovalAndDoesNotCallGitHubWhenDenied() = runBlocking {
        val transport = FakeTransport(mutableListOf(GitHubApiResponse(204, "")))
        val adapter = GitHubActionsBuildToolAdapter(token, transport)
        var rejected = false
        try {
            adapter.dispatchBuild("owner/repo", "build-apk.yml", "feature/test", ownerApproved = false)
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
        assertTrue(transport.calls.isEmpty())
    }

    @Test fun approvedDispatchCallsWorkflowDispatchEndpoint() = runBlocking {
        val transport = FakeTransport(mutableListOf(GitHubApiResponse(204, "")))
        val adapter = GitHubActionsBuildToolAdapter(token, transport)
        val receipt = adapter.dispatchBuild("owner/repo", "build-apk.yml", "feature/test", ownerApproved = true)

        assertTrue(receipt.accepted)
        assertEquals("POST", transport.calls.single().first)
        assertTrue("Unexpected URL: ${transport.calls.single().second}", transport.calls.single().second.contains("/actions/workflows/build-apk.yml/dispatches"))
        assertEquals("feature/test", org.json.JSONObject(transport.calls.single().third!!).optString("ref"))
    }

    @Test fun readsRealRunStatusWithoutAssumingSuccess() = runBlocking {
        val body = """{"workflow_runs":[{"id":987,"run_number":12,"status":"completed","conclusion":"failure","html_url":"https://github.com/owner/repo/actions/runs/987","head_sha":"$sha","created_at":"2026-12-27T04:00:00Z"}]}"""
        val transport = FakeTransport(mutableListOf(GitHubApiResponse(200, body)))
        val adapter = GitHubActionsBuildToolAdapter(token, transport)

        val run = adapter.findRun("owner/repo", "build-apk.yml", "feature/test", sha)

        assertEquals(987L, run?.runId)
        assertEquals("completed", run?.status)
        assertEquals("failure", run?.conclusion)
        assertEquals(sha, run?.headSha)
    }

    @Test fun doesNotReturnRunForDifferentCommit() = runBlocking {
        val body = """{"workflow_runs":[{"id":987,"run_number":12,"status":"completed","conclusion":"success","html_url":"https://github.com/owner/repo/actions/runs/987","head_sha":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","created_at":"2026-12-27T04:00:00Z"}]}"""
        val transport = FakeTransport(mutableListOf(GitHubApiResponse(200, body)))
        val adapter = GitHubActionsBuildToolAdapter(token, transport)

        assertNull(adapter.findRun("owner/repo", "build-apk.yml", "feature/test", sha))
        assertFalse(transport.calls.isEmpty())
    }
}
