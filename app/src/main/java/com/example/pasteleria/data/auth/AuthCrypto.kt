package com.example.pasteleria.data.auth

import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64

data class SecretHash(
    val hash: String,
    val salt: String,
    val iterations: Int = AuthCrypto.HASH_ITERATIONS
)

object AuthCrypto {
    const val HASH_ITERATIONS = 600_000
    private const val HASH_BYTES = 32
    private const val SALT_BYTES = 16
    private val random = SecureRandom()
    private const val RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun hashPassword(password: String): SecretHash = hashSecret(password)

    fun hashRecoveryCode(code: String): SecretHash = hashSecret(normalizeRecoveryCode(code))

    fun verify(
        secret: String,
        salt: String,
        expectedHash: String,
        normalizeCode: Boolean = false,
        iterations: Int = HASH_ITERATIONS
    ): Boolean {
        val normalized = if (normalizeCode) normalizeRecoveryCode(secret) else secret
        if (normalized.isEmpty()) return false
        val actual = derive(normalized, Base64.Default.decode(salt), iterations)
        val expected = Base64.Default.decode(expectedHash)
        return MessageDigest.isEqual(actual, expected)
    }

    fun randomSalt(): ByteArray = ByteArray(SALT_BYTES).also(random::nextBytes)

    fun newRecoveryCode(): String {
        val bytes = ByteArray(20).also(random::nextBytes)
        val bits = StringBuilder(32)
        var accumulator = 0
        var bitCount = 0
        for (byte in bytes) {
            accumulator = (accumulator shl 8) or (byte.toInt() and 0xff)
            bitCount += 8
            while (bitCount >= 5) {
                bitCount -= 5
                bits.append(RECOVERY_ALPHABET[(accumulator shr bitCount) and 31])
            }
        }
        return bits.toString().chunked(4).joinToString("-")
    }

    fun normalizeRecoveryCode(code: String): String =
        code.filter(Char::isLetterOrDigit).uppercase()

    fun hashSessionToken(token: ByteArray): String =
        Base64.Default.encode(MessageDigest.getInstance("SHA-256").digest(token))

    fun newSessionToken(): ByteArray = ByteArray(32).also(random::nextBytes)

    fun encodeToken(token: ByteArray): String = Base64.Default.encode(token)

    fun decodeToken(token: String): ByteArray = Base64.Default.decode(token)

    private fun hashSecret(secret: String): SecretHash {
        val salt = randomSalt()
        val hash = derive(secret, salt, HASH_ITERATIONS)
        return SecretHash(
            hash = Base64.Default.encode(hash),
            salt = Base64.Default.encode(salt),
            iterations = HASH_ITERATIONS
        )
    }

    private fun derive(secret: String, salt: ByteArray, iterations: Int): ByteArray {
        val key = SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        val firstBlock = ByteBuffer.allocate(salt.size + 4)
            .put(salt)
            .putInt(1)
            .array()
        var current = mac.doFinal(firstBlock)
        val result = current.copyOf(HASH_BYTES)
        for (iteration in 2..iterations.coerceIn(1, 2_000_000)) {
            current = mac.doFinal(current)
            for (index in result.indices) result[index] = (result[index].toInt() xor current[index].toInt()).toByte()
        }
        return result
    }
}
