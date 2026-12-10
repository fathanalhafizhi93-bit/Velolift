package com.fathan.ironpulse.util

import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

internal object GoogleSignInNonceHelper {

    private val secureRandom = SecureRandom()

    fun generateHashedNonce(): String {
        val rawBytes = ByteArray(32)
        secureRandom.nextBytes(rawBytes)
        val digest = MessageDigest.getInstance("SHA-256").digest(rawBytes)
        return digest.joinToString(separator = "") { "%02x".format(it) }
    }

    fun verifyIdTokenNonce(idToken: String, expectedHashedNonce: String): Boolean {
        if (idToken.isBlank() || expectedHashedNonce.isBlank()) return false
        val parts = idToken.split('.')
        if (parts.size != 3 || parts[1].isBlank()) return false
        return runCatching {
            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            val payloadJson = JSONObject(String(payloadBytes, Charsets.UTF_8))
            val tokenNonce = payloadJson.optString("nonce", "")
            if (tokenNonce.isEmpty()) return@runCatching false
            MessageDigest.isEqual(
                tokenNonce.toByteArray(Charsets.UTF_8),
                expectedHashedNonce.toByteArray(Charsets.UTF_8)
            )
        }.getOrDefault(false)
    }
}
