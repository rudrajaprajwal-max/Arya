package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AgentDelegationRulesTest {
    @Test fun managerCanOnlyDelegateToItsFourDepartmentHeads() {
        assertEquals(listOf("HOD-01", "HOD-02", "HOD-03", "HOD-04"),
            AgentDelegationRules.immediateReports("MGR-01"))
        assertTrue(AgentDelegationRules.immediateReports("MGR-01").none { it == "TL-01" })
    }

    @Test fun departmentHeadCanOnlyDelegateToItsTeamLeads() {
        val leads = AgentDelegationRules.immediateReports("HOD-02")
        assertTrue(leads.isNotEmpty())
        assertTrue(leads.all { it.startsWith("TL-") })
        assertTrue(leads.all { it.substringAfter('-').toInt() in (2..75 step 20) })
    }

    @Test fun teamLeadCanOnlyDelegateToSpecialistsInItsDepartment() {
        val specialists = AgentDelegationRules.immediateReports("TL-021")
        assertTrue(specialists.isNotEmpty())
        assertTrue(specialists.all { it.startsWith("SP-") })
        assertTrue(specialists.all { it.substringAfter('-').toInt() in listOf(21,96,171,246,321,396) })
    }

    @Test fun delegationChainValidatesManagerToHodToTeamLeadToSpecialist() {
        fun payload(agentId: String) =
            """{"tasks":[{"agentId":"$agentId","title":"Assigned work","instruction":"Complete and report evidence"}]}"""

        val managerTasks = AgentDelegationRules.parseAndValidate("MGR-01", payload("HOD-01"))
        assertEquals("HOD-01", managerTasks.single().agentId)

        val hodTasks = AgentDelegationRules.parseAndValidate(managerTasks.single().agentId, payload("TL-001"))
        assertEquals("TL-001", hodTasks.single().agentId)

        val leadTasks = AgentDelegationRules.parseAndValidate(hodTasks.single().agentId, payload("SP-001"))
        assertEquals("SP-001", leadTasks.single().agentId)
        assertTrue(AgentDelegationRules.immediateReports("SP-001").isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun modelCannotDelegateOutsideImmediateReportingLayer() {
        AgentDelegationRules.parseAndValidate("MGR-01",
            """{"tasks":[{"agentId":"SP-001","title":"Build","instruction":"Build the app"}]}""")
    }

    @Test fun validModelDelegationIsAccepted() {
        val items = AgentDelegationRules.parseAndValidate("MGR-01",
            """{"tasks":[{"agentId":"HOD-01","title":"Architecture review","instruction":"Review module boundaries"},{"agentId":"HOD-02","title":"Android review","instruction":"Inspect app build"}]}""")
        assertEquals(2, items.size)
    }
}
