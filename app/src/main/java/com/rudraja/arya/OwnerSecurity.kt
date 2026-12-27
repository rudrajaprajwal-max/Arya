package com.rudraja.arya

import android.content.Context
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicBoolean
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume

/**
 * Owner proof exists only in memory and is issued only after BIOMETRIC_STRONG succeeds.
 * There is deliberately no device-credential, password, or application-PIN fallback.
 */
class OwnerBiometricGate(private val activity: FragmentActivity) {
    fun availability(): OwnerBiometricAvailability {
        val manager = BiometricManager.from(activity)
        val result = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> OwnerBiometricAvailability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> OwnerBiometricAvailability.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> OwnerBiometricAvailability.NO_HARDWARE
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> OwnerBiometricAvailability.TEMPORARILY_UNAVAILABLE
            else -> OwnerBiometricAvailability.UNSUPPORTED
        }
    }

    suspend fun authenticate(reason: String): OwnerBiometricResult =
        suspendCancellableCoroutine { continuation ->
            if (availability() != OwnerBiometricAvailability.AVAILABLE) {
                continuation.resume(OwnerBiometricResult.Unavailable(availability()))
                return@suspendCancellableCoroutine
            }
            val prompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        if (continuation.isActive) continuation.resume(
                            OwnerBiometricResult.Verified(OwnerBiometricProof(SystemClock.elapsedRealtime()))
                        )
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (continuation.isActive) continuation.resume(
                            OwnerBiometricResult.Failed(errorCode, errString.toString())
                        )
                    }
                    override fun onAuthenticationFailed() {
                        // Keep the native prompt open for another biometric attempt.
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("RUDRAJA Owner Verification")
                .setSubtitle(reason.take(120))
                .setDescription("Authenticate with an enrolled strong biometric. No app PIN fallback is available.")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButtonText("Cancel")
                .build()
            prompt.authenticate(info)
            continuation.invokeOnCancellation { prompt.cancelAuthentication() }
        }
}

enum class OwnerBiometricAvailability { AVAILABLE, NOT_ENROLLED, NO_HARDWARE, TEMPORARILY_UNAVAILABLE, UNSUPPORTED }
sealed interface OwnerBiometricResult {
    data class Verified internal constructor(val proof: OwnerBiometricProof) : OwnerBiometricResult
    data class Failed(val code: Int, val message: String) : OwnerBiometricResult
    data class Unavailable(val availability: OwnerBiometricAvailability) : OwnerBiometricResult
}
class OwnerBiometricProof internal constructor(private val issuedAtElapsedMillis: Long) {\n    private val consumed = AtomicBoolean(false)\n    internal fun consume(): Boolean = SystemClock.elapsedRealtime() - issuedAtElapsedMillis in 0..30_000L && consumed.compareAndSet(false, true)\n}

enum class ApprovalState { PENDING, APPROVED, REJECTED, EXPIRED }
data class ApprovalRequest(
    val id: String,
    val ownerAction: String,
    val summary: String,
    val payloadSha256: String,
    val requestedBy: String,
    val createdAt: Long,
    val expiresAt: Long,
    val state: ApprovalState,
    val decidedAt: Long? = null,
    val decisionNote: String = ""
)
data class ApprovalAuditEvent(
    val sequence: Long,
    val requestId: String,
    val actor: String,
    val action: String,
    val timestamp: Long,
    val previousHash: String,
    val eventHash: String
)

/**
 * Encrypted local approval queue. AES-GCM protects persisted queue/audit content using
 * Android Keystore. Each audit event is hash-chained; a broken chain fails closed.
 * Owner-only decisions require a fresh biometric proof for each action.
 */
class SecureApprovalQueue(context: Context) {
    private val file = File(context.applicationContext.filesDir, "rudraja_approval_queue.v1")
    private val lock = Any()
    private val keyAlias = "rudraja.approvals.aes.v1"
    private val macAlias = "rudraja.approvals.hmac.v1"

    fun enqueue(
        ownerAction: String,
        summary: String,
        payload: ByteArray,
        requestedBy: String,
        ttlMillis: Long = 24 * 60 * 60 * 1000L
    ): ApprovalRequest = synchronized(lock) {
        require(ownerAction.isNotBlank() && summary.isNotBlank() && requestedBy.isNotBlank())
        require(ttlMillis in 60_000L..(30L * 24 * 60 * 60 * 1000))
        val now = System.currentTimeMillis()
        val request = ApprovalRequest(
            id = java.util.UUID.randomUUID().toString(),
            ownerAction = ownerAction.take(100),
            summary = summary.take(500),
            payloadSha256 = sha256(payload),
            requestedBy = requestedBy.take(100),
            createdAt = now,
            expiresAt = now + ttlMillis,
            state = ApprovalState.PENDING
        )
        val root = readRoot()
        root.getJSONArray("requests").put(request.toJson())
        appendAudit(root, request.id, requestedBy, "REQUESTED", now)
        writeRoot(root)
        request
    }

    fun pending(): List<ApprovalRequest> = synchronized(lock) {
        val root = readRoot()
        val requests = root.getJSONArray("requests")
        val now = System.currentTimeMillis()
        buildList {
            for (i in 0 until requests.length()) {
                val item = requests.getJSONObject(i)
                var request = item.toApproval()
                if (request.state == ApprovalState.PENDING && now >= request.expiresAt) {
                    request = request.copy(state = ApprovalState.EXPIRED, decidedAt = now, decisionNote = "Expired automatically")
                    requests.put(i, request.toJson())
                    appendAudit(root, request.id, "system", "EXPIRED", now)
                }
                if (request.state == ApprovalState.PENDING) add(request)
            }
        }.also { writeRoot(root) }
    }

    fun history(): List<ApprovalRequest> = synchronized(lock) {
        val requests = readRoot().getJSONArray("requests")
        (0 until requests.length()).map { requests.getJSONObject(it).toApproval() }
    }

    fun auditTrail(): List<ApprovalAuditEvent> = synchronized(lock) {
        val root = readRoot()
        verifyAudit(root)
        val events = root.getJSONArray("audit")
        (0 until events.length()).map { events.getJSONObject(it).toAudit() }
    }

    fun decide(
        requestId: String,
        approve: Boolean,
        proof: OwnerBiometricProof,
        note: String = ""
    ): ApprovalRequest = synchronized(lock) {
        require(proof.consume()) { "A fresh, unused owner biometric proof is required." }
        val root = readRoot()
        val requests = root.getJSONArray("requests")
        val index = (0 until requests.length()).firstOrNull {
            requests.getJSONObject(it).optString("id") == requestId
        } ?: error("Approval request not found.")
        val current = requests.getJSONObject(index).toApproval()
        require(current.state == ApprovalState.PENDING) { "Only pending requests can be decided." }
        val now = System.currentTimeMillis()
        require(now < current.expiresAt) { "Approval request has expired." }
        val next = current.copy(
            state = if (approve) ApprovalState.APPROVED else ApprovalState.REJECTED,
            decidedAt = now,
            decisionNote = note.take(500)
        )
        requests.put(index, next.toJson())
        appendAudit(root, requestId, "owner-biometric", if (approve) "APPROVED" else "REJECTED", now)
        writeRoot(root)
        next
    }

    private fun readRoot(): JSONObject {
        if (!file.exists()) return JSONObject().put("version", 1).put("requests", JSONArray()).put("audit", JSONArray())
        val bytes = file.readBytes()
        require(bytes.size > 28) { "Approval store is corrupt." }
        val iv = bytes.copyOfRange(0, 12)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, aesKey(), GCMParameterSpec(128, iv))
        val plain = cipher.doFinal(bytes.copyOfRange(12, bytes.size))
        return try {
            JSONObject(String(plain, Charsets.UTF_8)).also(::verifyAudit)
        } finally { plain.fill(0) }
    }

    private fun writeRoot(root: JSONObject) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, aesKey())
        val encrypted = cipher.doFinal(root.toString().toByteArray(Charsets.UTF_8))
        val output = cipher.iv + encrypted
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeBytes(output)
        if (!temp.renameTo(file)) {
            file.writeBytes(output)
            temp.delete()
        }
    }

    private fun aesKey(): SecretKey = getOrCreateKey(keyAlias, KeyPropertiesSpec.AES)
    private fun hmacKey(): SecretKey = getOrCreateKey(macAlias, KeyPropertiesSpec.HMAC)

    private fun getOrCreateKey(alias: String, type: String): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(type, "AndroidKeyStore")
        val builder = android.security.keystore.KeyGenParameterSpec.Builder(
            alias,
            if (type == KeyPropertiesSpec.AES)
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
            else android.security.keystore.KeyProperties.PURPOSE_SIGN or android.security.keystore.KeyProperties.PURPOSE_VERIFY
        )
        if (type == KeyPropertiesSpec.AES) {
            builder.setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
        } else {
            builder.setDigests(android.security.keystore.KeyProperties.DIGEST_SHA256)
        }
        generator.init(builder.build())
        return generator.generateKey()
    }

    private fun appendAudit(root: JSONObject, requestId: String, actor: String, action: String, time: Long) {
        val events = root.getJSONArray("audit")
        val previous = if (events.length() == 0) "GENESIS" else events.getJSONObject(events.length() - 1).optString("eventHash")
        val sequence = events.length().toLong() + 1
        val canonical = "$sequence|$requestId|$actor|$action|$time|$previous"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(hmacKey())
        val hash = android.util.Base64.encodeToString(mac.doFinal(canonical.toByteArray()), android.util.Base64.NO_WRAP)
        events.put(JSONObject().put("sequence", sequence).put("requestId", requestId).put("actor", actor)
            .put("action", action).put("timestamp", time).put("previousHash", previous).put("eventHash", hash))
    }

    private fun verifyAudit(root: JSONObject) {
        val events = root.optJSONArray("audit") ?: JSONArray()
        var previous = "GENESIS"
        for (i in 0 until events.length()) {
            val event = events.getJSONObject(i)
            val canonical = "${event.getLong("sequence")}|${event.getString("requestId")}|${event.getString("actor")}|${event.getString("action")}|${event.getLong("timestamp")}|$previous"
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(hmacKey())
            val expected = android.util.Base64.encodeToString(mac.doFinal(canonical.toByteArray()), android.util.Base64.NO_WRAP)
            require(event.optString("previousHash") == previous && MessageDigest.isEqual(
                expected.toByteArray(), event.optString("eventHash").toByteArray()
            )) { "Approval audit integrity check failed; queue is locked." }
            previous = expected
        }
    }

    private fun sha256(bytes: ByteArray): String =
        android.util.Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes), android.util.Base64.NO_WRAP)

    private fun ApprovalRequest.toJson() = JSONObject().put("id", id).put("ownerAction", ownerAction)
        .put("summary", summary).put("payloadSha256", payloadSha256).put("requestedBy", requestedBy)
        .put("createdAt", createdAt).put("expiresAt", expiresAt).put("state", state.name)
        .put("decidedAt", decidedAt ?: JSONObject.NULL).put("decisionNote", decisionNote)

    private fun JSONObject.toApproval() = ApprovalRequest(
        getString("id"), getString("ownerAction"), getString("summary"), getString("payloadSha256"),
        getString("requestedBy"), getLong("createdAt"), getLong("expiresAt"),
        ApprovalState.valueOf(getString("state")),
        if (isNull("decidedAt")) null else getLong("decidedAt"), optString("decisionNote")
    )

    private fun JSONObject.toAudit() = ApprovalAuditEvent(
        getLong("sequence"), getString("requestId"), getString("actor"), getString("action"),
        getLong("timestamp"), getString("previousHash"), getString("eventHash")
    )

    private object KeyPropertiesSpec {
        const val AES = "AES"
        const val HMAC = "HmacSHA256"
    }
}
