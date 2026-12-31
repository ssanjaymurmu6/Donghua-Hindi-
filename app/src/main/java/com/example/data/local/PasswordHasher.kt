package com.example.data.local

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic password hashing for local Room accounts.
 * Stores format: algorithm$iterations$base64Salt$base64Hash
 */
object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val ITERATIONS = 100_000

    private fun preferredAlgorithm(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            "PBKDF2WithHmacSHA256"
        } else {
            "PBKDF2WithHmacSHA1"
        }

    fun hash(password: String): String {
        val algorithm = preferredAlgorithm()
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(password, salt, ITERATIONS, algorithm)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
        return "$algorithm$$ITERATIONS$$saltB64$$hashB64"
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split("$")
        if (parts.size != 4) return false
        val algorithm = parts[0]
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull() ?: return false
        val expectedHash = runCatching { Base64.decode(parts[3], Base64.NO_WRAP) }.getOrNull() ?: return false
        val actualHash = runCatching { deriveKey(password, salt, iterations, algorithm) }.getOrNull() ?: return false
        return MessageDigest.isEqual(expectedHash, actualHash)
    }

    private fun deriveKey(
        password: String,
        salt: ByteArray,
        iterations: Int,
        algorithm: String
    ): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
