package com.rudraja.arya

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentTaskWorkerFailureClassifierTest {
    @Test fun retriesRateLimitAndServerFailures() {
        assertTrue(isTransientAgentProviderFailure("AI provider returned HTTP 429"))
        assertTrue(isTransientAgentProviderFailure("AI provider returned HTTP 503"))
    }

    @Test fun retriesNetworkAndTimeoutFailures() {
        assertTrue(isTransientAgentProviderFailure("Timed out waiting for 65000 ms"))
        assertTrue(isTransientAgentProviderFailure("Read timed out"))
        assertTrue(isTransientAgentProviderFailure("Connection reset by peer"))
        assertTrue(isTransientAgentProviderFailure("Service temporarily unavailable"))
    }

    @Test fun doesNotRetryPermanentCredentialOrRequestFailures() {
        assertFalse(isTransientAgentProviderFailure("AI provider returned HTTP 401"))
        assertFalse(isTransientAgentProviderFailure("Invalid model ID"))
        assertFalse(isTransientAgentProviderFailure("Malformed request body"))
    }
}
