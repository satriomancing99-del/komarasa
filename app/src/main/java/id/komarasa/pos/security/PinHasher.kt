package id.komarasa.pos.security

import java.security.MessageDigest
import java.security.SecureRandom

object PinHasher {
    private const val ALGORITHM = "SHA-256"
    private val secureRandom = SecureRandom()

    /**
     * Generates a secure random 16-byte salt, returned as a hexadecimal string.
     */
    fun generateSalt(): String {
        val saltBytes = ByteArray(16)
        secureRandom.nextBytes(saltBytes)
        return saltBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Hashes the given PIN combined with the salt using SHA-256.
     */
    fun hashPin(pin: String, salt: String): String {
        return try {
            val digest = MessageDigest.getInstance(ALGORITHM)
            val input = pin + salt
            val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            // Fallback (should not occur for standard SHA-256)
            pin
        }
    }

    /**
     * Verifies if the entered PIN matches the correct hash when hashed with the salt.
     */
    fun verifyPin(pin: String, salt: String, correctHash: String): Boolean {
        val hashedInput = hashPin(pin, salt)
        return hashedInput == correctHash
    }
}
