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
        assertTrue(leads.all { it.matches(Regex("TL-[0-9]{3}")) })
        assertTrue(leads.all { it.substringAfter('-').toInt() in (2..75 step 20) })
    }

    @Test fun teamLeadCanOnlyDelegateToSpecialistsInItsDepartment() {
        val specialists = AgentDelegationRules.immediateReports("TL-021")
        assertTrue(specialists.isNotEmpty())
        assertTrue(specialists.all { it.startsWith("SP-") })
        assertTrue(specialists.all { it.substringAfter('-').toInt() in listOf(21,96,171,246,321,396) })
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
