package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RudrajaAgentOrganizationTest {
    @Test
    fun organizationRegistersEightDistinctRoles() {
        assertEquals(8, RudrajaAgentOrganization.roles.size)
        assertEquals(8, RudrajaAgentOrganization.roles.map { it.agentId }.toSet().size)
    }

    @Test
    fun missingProviderNeverMarksAgentsModelReady() {
        val members = RudrajaAgentOrganization.members(null)
        assertEquals(0, RudrajaAgentOrganization.modelReadyCount(members))
        assertTrue(members.all { it.status == AgentOrganizationStatus.CONFIGURATION_REQUIRED })
        assertTrue(members.all { it.runtimeProfile == null })
    }

    @Test
    fun incompleteProviderReadinessFailsClosed() {
        val readiness = AgentProviderReadiness("openai", "configured-model", true, true, false)
        val members = RudrajaAgentOrganization.members(readiness)
        assertEquals(0, RudrajaAgentOrganization.modelReadyCount(members))
        assertTrue(members.all { it.runtimeProfile == null })
    }

    @Test
    fun fullyVerifiedProviderCreatesModelReadyProfiles() {
        val readiness = AgentProviderReadiness("openai", "configured-model", true, true, true)
        val members = RudrajaAgentOrganization.members(readiness)
        assertEquals(8, RudrajaAgentOrganization.modelReadyCount(members))
        assertTrue(members.all { it.status == AgentOrganizationStatus.MODEL_READY })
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
