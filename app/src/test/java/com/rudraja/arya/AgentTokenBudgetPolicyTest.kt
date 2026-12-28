package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentTokenBudgetPolicyTest {
    @Test fun missingPromptUsageBlocksReportAcceptance() {
        assertFalse(AgentTokenBudgetPolicy.hasVerifiedUsage(null, 50, 1200))
    }

    @Test fun missingCompletionUsageBlocksReportAcceptance() {
        assertFalse(AgentTokenBudgetPolicy.hasVerifiedUsage(80, null, 1200))
    }

    @Test fun negativeOrOverLimitUsageIsRejected() {
        assertFalse(AgentTokenBudgetPolicy.hasVerifiedUsage(-1, 10, 1200))
        assertFalse(AgentTokenBudgetPolicy.hasVerifiedUsage(10, 1201, 1200))
    }

    @Test fun validProviderReportedUsageIsAccepted() {
        assertTrue(AgentTokenBudgetPolicy.hasVerifiedUsage(80, 1200, 1200))
        assertTrue(AgentTokenBudgetPolicy.hasVerifiedUsage(0, 0, 1200))
    }

    @Test fun remainingBudgetUsesTaskTreeCompletionUsage() {
        assertEquals(6000, AgentTokenBudgetPolicy.remainingCompletionBudget(0).toLong())
        assertEquals(2500, AgentTokenBudgetPolicy.remainingCompletionBudget(3500).toLong())
        assertEquals(0, AgentTokenBudgetPolicy.remainingCompletionBudget(6500).toLong())
        assertEquals(0, AgentTokenBudgetPolicy.remainingCompletionBudget(-20).toLong())
    }
}
