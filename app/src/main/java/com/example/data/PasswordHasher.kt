package com.example.data

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Local salted password hashing using PBKDF2.
 * Uses PBKDF2WithHmacSHA256 on API 26+ and falls back to PBKDF2WithHmacSHA1 on API 24-25.
 * Stores format: algorithm$iterations$base64Salt$base64Hash
 */
object PasswordHasher {
  private const val SALT_BYTES = 16
  private const val KEY_LENGTH_BITS = 256
  private const val ITERATIONS_SHA256 = 100_000
  private const val ITERATIONS_SHA1 = 65_536

  fun hash(password: CharArray): String {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      "PBKDF2WithHmacSHA256"
    } else {
      "PBKDF2WithHmacSHA1"
    }
    val iterations = if (algorithm == "PBKDF2WithHmacSHA256") {
      ITERATIONS_SHA256
    } else {
      ITERATIONS_SHA1
    }
    val derived = derive(password, salt, algorithm, iterations)
    val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
    val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
    return listOf(algorithm, iterations.toString(), saltB64, hashB64).joinToString("$")
  }

  fun verify(password: CharArray, storedHash: String): Boolean {
    val parts = storedHash.split("$")
    if (parts.size != 4) return false
    val algorithm = parts[0]
    val iterations = parts[1].toIntOrNull() ?: return false
    val salt = try {
      Base64.decode(parts[2], Base64.NO_WRAP)
    } catch (_: IllegalArgumentException) {
      return false
    }
    val expectedHash = try {
      Base64.decode(parts[3], Base64.NO_WRAP)
    } catch (_: IllegalArgumentException) {
      return false
    }
    val actualHash = try {
      derive(password, salt, algorithm, iterations)
    } catch (_: Exception) {
      return false
    }
    return MessageDigest.isEqual(actualHash, expectedHash)
  }

  private fun derive(
    password: CharArray,
    salt: ByteArray,
    algorithm: String,
    iterations: Int,
  ): ByteArray {
    val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(algorithm)
      factory.generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }
}
