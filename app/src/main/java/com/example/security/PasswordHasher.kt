package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
  private const val ALGORITHM = "PBKDF2WithHmacSHA1"
  private const val ITERATIONS = 10_000
  private const val KEY_LENGTH_BITS = 256
  private val secureRandom = SecureRandom()

  const val ADMIN_SEED_PHONE = "0553010990"
  const val ADMIN_SEED_SALT_HEX = "486962614372697374616c536968656d"

  // Salted PBKDF2-HMAC-SHA1 digest for the seeded admin credential
  const val ADMIN_SEED_HASH_HEX =
    "12c6ee4f85613f9e8d008bbf009b7aa78b22af86bd8bafbf151c5b384e619e1a"

  fun normalizePhone(rawPhone: String): String {
    val builder = StringBuilder()
    for (ch in rawPhone.trim()) {
      when (ch) {
        in '0'..'9' -> builder.append(ch)
        in '٠'..'٩' -> builder.append(('0'.code + (ch.code - '٠'.code)).toChar())
        in '۰'..'۹' -> builder.append(('0'.code + (ch.code - '۰'.code)).toChar())
      }
    }
    return builder.toString()
  }

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    secureRandom.nextBytes(bytes)
    return encodeHex(bytes)
  }

  fun hashPassword(password: String, saltHex: String): String {
    val saltBytes = decodeHex(saltHex)
    val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(ALGORITHM)
      val encoded = factory.generateSecret(spec).encoded
      encodeHex(encoded)
    } finally {
      spec.clearPassword()
    }
  }

  fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
    if (saltHex.isBlank() || expectedHashHex.isBlank()) return false
    val candidate = hashPassword(password, saltHex)
    return MessageDigest.isEqual(
      candidate.toByteArray(Charsets.UTF_8),
      expectedHashHex.toByteArray(Charsets.UTF_8),
    )
  }

  private fun encodeHex(bytes: ByteArray): String {
    val hexChars = "0123456789abcdef"
    val out = StringBuilder(bytes.size * 2)
    for (b in bytes) {
      val v = b.toInt() and 0xFF
      out.append(hexChars[v ushr 4])
      out.append(hexChars[v and 0x0F])
    }
    return out.toString()
  }

  private fun decodeHex(hex: String): ByteArray {
    val clean = hex.trim()
    val len = clean.length
    val data = ByteArray(len / 2)
    var i = 0
    while (i + 1 < len) {
      val hi = Character.digit(clean[i], 16)
      val lo = Character.digit(clean[i + 1], 16)
      data[i / 2] = ((hi shl 4) + lo).toByte()
      i += 2
    }
    return data
  }
}
