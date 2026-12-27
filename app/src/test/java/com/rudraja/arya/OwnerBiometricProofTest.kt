package com.rudraja.arya

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import android.os.SystemClock

class OwnerBiometricProofTest {
    @Test fun proofCanAuthorizeOnlyOneDecision() {
        val proof = OwnerBiometricProof(SystemClock.elapsedRealtime())
        assertTrue(proof.consume())
        assertFalse(proof.consume())
    }

    @Test fun proofExpiresAfterThirtySeconds() {
        val proof = OwnerBiometricProof(SystemClock.elapsedRealtime() - 30_001L)
        assertFalse(proof.consume())
    }
}
