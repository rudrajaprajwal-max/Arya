package com.rudraja.arya

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerBiometricProofTest {
    @Test fun proofCanAuthorizeOnlyOneDecision() {
        val proof = OwnerBiometricProof(System.nanoTime())
        assertTrue(proof.consume())
        assertFalse(proof.consume())
    }

    @Test fun proofExpiresAfterThirtySeconds() {
        val proof = OwnerBiometricProof(System.nanoTime() - 30_001_000_000L)
        assertFalse(proof.consume())
    }
}
