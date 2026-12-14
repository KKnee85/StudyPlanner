
package com.swe.studyplanner

import java.security.SecureRandom
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    const val ITERATIONS = 600000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16
    
    fun hashPassword(password: String): Pair<String, String> {

        // Generate a random salt
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        // Generate the password hash
        val hash = generateHash(password, salt, ITERATIONS)

        // Convert salt and hash into strings for JSON storage
        val encodedSalt = Base64.getEncoder().encodeToString(salt)
        val encodedHash = Base64.getEncoder().encodeToString(hash)

        return Pair(encodedHash, encodedSalt)
    }

    fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String,
        iterations: Int
    ): Boolean {

        val salt = Base64.getDecoder().decode(storedSalt)
        val expectedHash = Base64.getDecoder().decode(storedHash)

        val enteredHash = generateHash(password, salt, iterations)

        // Compare hashes without an early exit on the first differing byte
        return MessageDigest.isEqual(expectedHash, enteredHash)
    }

    private fun generateHash(
        password: String,
        salt: ByteArray,
        iterations: Int
    ): ByteArray {

        val passwordChars = password.toCharArray()

        val spec = PBEKeySpec(
            passwordChars,
            salt,
            iterations,
            KEY_LENGTH
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }
}
