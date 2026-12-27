package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentTrainingCatalogTest {
    @Test fun curriculumRegistersExactlyFiveHundredUniqueRoleProfiles() {
        val profiles = AgentTrainingCatalog.profiles
        assertEquals(500, profiles.size)
        assertEquals(500, profiles.map { it.agentId }.toSet().size)
        assertEquals(mapOf("Executive Manager" to 5, "Department Head" to 20,
            "Team Lead" to 75, "Specialist" to 400), AgentTrainingCatalog.countsByTier())
        assertEquals(20, AgentTrainingCatalog.departmentCount())
    }

    @Test fun everyProfileHasMissionCompetenciesAndEvidenceRequirements() {
        AgentTrainingCatalog.profiles.forEach { profile ->
            assertTrue(profile.mission.isNotBlank())
            assertTrue(profile.competencies.isNotEmpty())
            assertTrue(profile.operatingInstructions.contains("Never claim tool calls"))
            assertTrue(profile.operatingInstructions.contains("owner approval"))
            assertEquals(listOf("summary","work performed or analysis","evidence and verification status","blockers and next action"),
                profile.requiredOutput)
        }
    }

    @Test fun roleLookupIsExactAndUnknownRolesDoNotReceiveAProfile() {
        assertNotNull(AgentTrainingCatalog.find("MGR-01"))
        assertNotNull(AgentTrainingCatalog.find("HOD-20"))
        assertNotNull(AgentTrainingCatalog.find("TL-075"))
        assertNotNull(AgentTrainingCatalog.find("SP-400"))
        assertNull(AgentTrainingCatalog.find("SP-401"))
        assertNull(AgentTrainingCatalog.find("unknown"))
    }

    @Test fun specialistProfilesCarryDepartmentSpecificCompetencies() {
        assertTrue(AgentTrainingCatalog.find("SP-008")!!.competencies.contains("KP rule separation"))
        assertTrue(AgentTrainingCatalog.find("SP-009")!!.competencies.contains("Parashari"))
        assertTrue(AgentTrainingCatalog.find("SP-010")!!.competencies.contains("Chaldean"))
        assertTrue(AgentTrainingCatalog.find("SP-015")!!.competencies.contains("least privilege"))
    }
}
