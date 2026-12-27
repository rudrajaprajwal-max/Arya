package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RudrajaAgentOrganizationTest {
    @Test
    fun organizationRegistersEightDistinctRoles() {
        assertEquals(8, RudrajaAgentOrganization.roles.size)
        assertEquals(8, RudrajaAgentOrganization.roles.map { it.agentId }.toSet().size)
    }

    @Test
    fun missingProviderNeverActivatesAgents() {
        val members = RudrajaAgentOrganization.members(null)
        assertEquals(0, RudrajaAgentOrganization.activeCount(members))
        assertTrue(members.all { it.status == AgentOrganizationStatus.CONFIGURATION_REQUIRED })
        assertTrue(members.all { it.runtimeProfile == null })
    }

    @Test
    fun incompleteProviderReadinessFailsClosed() {
        val readiness = AgentProviderReadiness(
            providerId = "openai",
            modelId = "configured-model",
            credentialAvailable = true,
            gatewayRegistered = true,
            healthCheckPassed = false
        )
        val members = RudrajaAgentOrganization.members(readiness)
        assertEquals(0, RudrajaAgentOrganization.activeCount(members))
        assertTrue(members.all { it.runtimeProfile == null })
    }

    @Test
    fun fullyVerifiedProviderCreatesReadyRuntimeProfiles() {
        val readiness = AgentProviderReadiness(
            providerId = "openai",
            modelId = "configured-model",
            credentialAvailable = true,
            gatewayRegistered = true,
            healthCheckPassed = true
        )
        val members = RudrajaAgentOrganization.members(readiness)
        assertEquals(8, RudrajaAgentOrganization.activeCount(members))
        assertTrue(members.all { it.runtimeProfile?.state == AgentRuntimeState.READY })
        assertTrue(members.all { it.runtimeProfile?.providerId == "openai" })
        assertTrue(members.all { it.runtimeProfile?.modelId == "configured-model" })
    }

    @Test
    fun ownerApprovalIsRequiredForPrivilegedCapabilities() {
        val ceo = RudrajaAgentOrganization.roles.first { it.agentId == "ceo-orchestrator" }
        val taskControl = ceo.toolGrants.first { it.toolId == "task-control" }
        assertTrue(taskControl.requiresOwnerApproval)
        assertTrue("create_task" in taskControl.allowedActions)

        val qa = RudrajaAgentOrganization.roles.first { it.agentId == "qa-engineer" }
        assertFalse(qa.toolGrants.any { it.requiresOwnerApproval && "merge" in it.allowedActions })
    }
}
