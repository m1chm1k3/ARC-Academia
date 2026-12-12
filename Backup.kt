package com.arc.academia.data

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Backup file: plain JSON, or AES-256-GCM encrypted JSON when a password is set. */
object Backup {
    private val MAGIC = "ARCENC1\n".toByteArray(Charsets.UTF_8)

    private fun derive(password: String, salt: ByteArray): SecretKeySpec {
        val f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return SecretKeySpec(f.generateSecret(spec).encoded, "AES")
    }

    fun encode(json: String, password: String): ByteArray {
        val plain = json.toByteArray(Charsets.UTF_8)
        if (password.isBlank()) return plain
        val rnd = SecureRandom()
        val salt = ByteArray(16).also { rnd.nextBytes(it) }
        val iv = ByteArray(12).also { rnd.nextBytes(it) }
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, derive(password, salt), GCMParameterSpec(128, iv))
        return MAGIC + salt + iv + c.doFinal(plain)
    }

    fun isEncrypted(b: ByteArray): Boolean =
        b.size > MAGIC.size + 28 && b.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)

    /** Returns the JSON text, or null when the password is wrong or the file is damaged. */
    fun decode(b: ByteArray, password: String): String? {
        return try {
            if (!isEncrypted(b)) {
                String(b, Charsets.UTF_8)
            } else {
                val salt = b.copyOfRange(MAGIC.size, MAGIC.size + 16)
                val iv = b.copyOfRange(MAGIC.size + 16, MAGIC.size + 28)
                val ct = b.copyOfRange(MAGIC.size + 28, b.size)
                val c = Cipher.getInstance("AES/GCM/NoPadding")
                c.init(Cipher.DECRYPT_MODE, derive(password, salt), GCMParameterSpec(128, iv))
                String(c.doFinal(ct), Charsets.UTF_8)
            }
        } catch (e: Exception) {
            null
        }
    }
}
