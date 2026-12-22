package id.my.jvm.katalogkursus.api.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 05.09
 */

/**
 * Hash password dengan PBKDF2-HMAC-SHA256 (bawaan JDK, tanpa dependency tambahan).
 * Format tersimpan: `pbkdf2_sha256$<iterasi>$<salt base64>$<hash base64>`.
 */
object Password {
    private const val PREFIKS = "pbkdf2_sha256"
    private const val ALGORITMA = "PBKDF2WithHmacSHA256"
    private const val ITERASI = 210_000
    private val acak = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(16).also(acak::nextBytes)
        val b64 = Base64.getEncoder()
        return listOf(PREFIKS, ITERASI.toString(), b64.encodeToString(salt), b64.encodeToString(turunkan(password, salt, ITERASI)))
            .joinToString("$")
    }

    fun cocok(password: String, tersimpan: String): Boolean {
        val bagian = tersimpan.split('$')
        if (bagian.size != 4 || bagian[0] != PREFIKS) return false
        val iterasi = bagian[1].toIntOrNull() ?: return false
        val b64 = Base64.getDecoder()
        val harapan = b64.decode(bagian[3])
        // Perbandingan waktu-konstan agar lama proses tidak membocorkan seberapa mirip password-nya.
        return MessageDigest.isEqual(turunkan(password, b64.decode(bagian[2]), iterasi, harapan.size), harapan)
    }

    private fun turunkan(password: String, salt: ByteArray, iterasi: Int, panjang: Int = 32): ByteArray =
        SecretKeyFactory.getInstance(ALGORITMA)
            .generateSecret(PBEKeySpec(password.toCharArray(), salt, iterasi, panjang * 8))
            .encoded
}
