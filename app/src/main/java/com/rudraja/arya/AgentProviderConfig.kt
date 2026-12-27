package com.rudraja.arya

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Local provider settings. API credentials are encrypted with an Android Keystore
 * AES-GCM key and are never written to source control or logged.
 */
class AgentProviderConfig(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("rudraja_agent_provider", Context.MODE_PRIVATE)
    private val alias = "rudraja.agent.provider.aes.v1"

    fun save(baseUrl: String, modelId: String, apiKey: String) {
        require(baseUrl.startsWith("https://")) { "Provider URL must use HTTPS." }
        require(modelId.isNotBlank() && apiKey.isNotBlank()) { "Model ID and API key are required." }
        val normalized = baseUrl.trim().trimEnd('/')
        val normalizedModelId = modelId.trim()
        val normalizedApiKey = apiKey.trim()
        require(!normalizedApiKey.any { it.isWhitespace() }) { "API key contains whitespace. Paste the complete key without spaces or line breaks." }
        val encrypted = encrypt(normalizedApiKey)
        check(prefs.edit().putString("base_url", normalized).putString("model_id", normalizedModelId)
            .putString("api_key", encrypted).commit()) { "Could not persist provider settings." }
    }

    fun baseUrl(): String? = prefs.getString("base_url", null)
    fun modelId(): String? = prefs.getString("model_id", null)
    fun isConfigured(): Boolean = !baseUrl().isNullOrBlank() && !modelId().isNullOrBlank() &&
        !prefs.getString("api_key", null).isNullOrBlank()

    internal fun apiKey(): String {
        val stored = prefs.getString("api_key", null) ?: error("Provider API key is not configured.")
        val parts = stored.split(':', limit = 2)
        require(parts.size == 2) { "Stored provider credential is invalid." }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    fun saveGitHubToken(token: String) {
        require(token.isNotBlank()) { "GitHub token is required." }
        check(prefs.edit().putString("github_token", encrypt(token.trim())).commit()) {
            "Could not save GitHub token."
        }
    }

    fun hasGitHubToken(): Boolean = !prefs.getString("github_token", null).isNullOrBlank()

    internal fun githubToken(): String {
        val stored = prefs.getString("github_token", null) ?: error("GitHub token is not configured.")
        val parts = stored.split(':', limit = 2)
        require(parts.size == 2) { "Stored GitHub token is invalid." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)))
        return String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8)
    }

    fun clearGitHubToken() {
        prefs.edit().remove("github_token").commit()
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val encrypted = Base64.encodeToString(cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        return "$iv:$encrypted"
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build())
        return generator.generateKey()
    }
}

/** OpenAI-compatible Chat Completions gateway. It calls a real HTTPS provider. */
class OpenAiCompatibleGateway(
    private val config: AgentProviderConfig,
    override val providerId: String = "openai-compatible",
    private val connectTimeoutMillis: Int = 15_000,
    private val readTimeoutMillis: Int = 60_000
) : AgentModelGateway {
    /** Checks credential acceptance independently of the selected chat model. */
    suspend fun verifyAuthentication(): String = withContext(Dispatchers.IO) {
        check(config.isConfigured()) { "AI provider is not configured in RUDRAJA settings." }
        val base = requireNotNull(config.baseUrl()).trimEnd('/')
        val endpoint = if (base.endsWith("/v1")) "$base/models" else "$base/v1/models"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            setRequestProperty("Authorization", "Bearer ${config.apiKey()}")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            when (status) {
                401 -> error("Authentication rejected (HTTP 401). The provider did not accept the saved credential. Check that it is an active API key for this provider; the key was not logged or transmitted anywhere except the HTTPS request.")
                403 -> error("Authentication reached the provider, but access is forbidden (HTTP 403). Check project or organisation permissions.")
                in 200..299 -> {
                    val data = JSONObject(responseText).optJSONArray("data")
                    val ids = (0 until (data?.length() ?: 0)).mapNotNull { index ->
                        data?.optJSONObject(index)?.optString("id")?.takeIf { it.isNotBlank() }
                    }
                    if (ids.isEmpty()) "Authentication accepted; provider returned no model catalogue."
                    else if (config.modelId()?.let { it in ids } == true) "Authentication accepted; configured model is listed by the provider."
                    else "Authentication accepted; configured model is not present in the provider's model catalogue. Verify model access and model ID."
                }
                else -> error("Provider authentication preflight returned HTTP $status: ${responseText.take(600)}")
            }
        } finally {
            connection.disconnect()
        }
    }

    override suspend fun execute(
        profile: AgentRuntimeProfile,
        request: AgentExecutionRequest,
        authorizedTools: List<AgentToolGrant>
    ): AgentModelResponse = withContext(Dispatchers.IO) {
        check(config.isConfigured()) { "AI provider is not configured in RUDRAJA settings." }
        val base = requireNotNull(config.baseUrl()).trimEnd('/')
        val endpoint = if (base.endsWith("/v1")) "$base/chat/completions" else "$base/v1/chat/completions"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            doOutput = true
            setRequestProperty("Authorization", "Bearer ${config.apiKey()}")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            val toolsDescription = authorizedTools.joinToString("\n") {
                "${it.toolId}: ${it.allowedActions.sorted().joinToString()} (approval=${it.requiresOwnerApproval})"
            }
            val body = JSONObject()
                .put("model", config.modelId())
                .put("messages", JSONArray()
                    .put(JSONObject().put("role", "system").put("content",
                        profile.systemInstructions + "\nAgent: ${profile.agentId}; Department: ${profile.department}.\nGranted tool descriptions (not executable adapters):\n" + toolsDescription))
                    .put(JSONObject().put("role", "user").put("content",
                        "Project: ${request.projectId}\nTask: ${request.taskId}\nInstruction: ${request.instruction}\nContext: ${request.context}")))
                .put("temperature", 0.2)
                .put("max_tokens", request.maxCompletionTokens.coerceIn(1, 1200))
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(status in 200..299) { "AI provider returned HTTP $status: ${responseText.take(1200)}" }
            val responseJson = JSONObject(responseText)
            val content = responseJson.getJSONArray("choices")
                .getJSONObject(0).getJSONObject("message").optString("content")
            check(content.isNotBlank()) { "AI provider returned an empty response." }
            val usage = responseJson.optJSONObject("usage")
            AgentModelResponse(content, emptyList(),
                promptTokens = usage?.takeIf { it.has("prompt_tokens") }?.optInt("prompt_tokens"),
                completionTokens = usage?.takeIf { it.has("completion_tokens") }?.optInt("completion_tokens"))
        } finally {
            connection.disconnect()
        }
    }
}
