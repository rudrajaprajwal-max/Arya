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
class GitHubRepositoryToolAdapterTest {
    private class FakeTransport(var response: GitHubApiResponse) : GitHubHttpTransport {
        var method: String? = null
        var url: String? = null
        var headers: Map<String, String> = emptyMap()
        var body: String? = null
        override fun execute(method: String, url: String, headers: Map<String, String>, body: String?): GitHubApiResponse {
            this.method = method
            this.url = url
            this.headers = headers
            this.body = body
            return response
        }
    }

    private val tokenSource = GitHubTokenSource { "test-token" }

    @Test fun readsAndDecodesRepositoryFile() = runBlocking {
        val encoded = Base64.getEncoder().encodeToString("package sample\n".toByteArray())
        val transport = FakeTransport(GitHubApiResponse(200,
            """{"name":"Sample.kt","path":"app/Sample.kt","sha":"0123456789012345678901234567890123456789","content":"$encoded","encoding":"base64"}"""))
        val adapter = GitHubRepositoryToolAdapter(tokenSource, transport)

        val file = adapter.readFile("owner/repo", "app/Sample.kt", "main")

        assertEquals("package sample\n", file.content)
        assertEquals("GET", transport.method)
        assertTrue(transport.url!!.contains("/repos/owner/repo/contents/app/Sample.kt?ref=main"))
        assertEquals("Bearer test-token", transport.headers["Authorization"])
    }

    @Test fun writeIsBlockedWithoutExplicitOwnerApproval() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(200, "{}"))
        val adapter = GitHubRepositoryToolAdapter(tokenSource, transport)
        var rejected = false
        try {
            adapter.updateFile("owner/repo", "README.md", "feature/test", "Update docs",
                "content", "0123456789012345678901234567890123456789", ownerApproved = false)
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
        assertFalse(transport.method == "PUT")
    }

    @Test fun approvedWriteIncludesExistingShaForConcurrencyProtection() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(200,
            """{"commit":{"sha":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"},"content":{"sha":"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"}}"""))
        val adapter = GitHubRepositoryToolAdapter(tokenSource, transport)
        val receipt = adapter.updateFile("owner/repo", "README.md", "feature/test", "Update docs",
            "updated content", "0123456789012345678901234567890123456789", ownerApproved = true)

        assertEquals("PUT", transport.method)
        assertTrue(transport.url!!.endsWith("/repos/owner/repo/contents/README.md"))
        assertTrue(transport.body!!.contains("\"sha\":\"0123456789012345678901234567890123456789\""))
        assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", receipt.commitSha)
    }

    @Test fun branchCreationRequiresOwnerApproval() = runBlocking {
        val transport = FakeTransport(GitHubApiResponse(201,
            """{"ref":"refs/heads/feature/test"}"""))
        val adapter = GitHubRepositoryToolAdapter(tokenSource, transport)
        var rejected = false
        try {
            adapter.createBranch("owner/repo", "feature/test",
                "0123456789012345678901234567890123456789", ownerApproved = false)
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
        assertEquals(null, transport.method)
    }
}
