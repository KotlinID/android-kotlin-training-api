package id.my.jvm.katalogkursus.api.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import id.my.jvm.katalogkursus.api.AppConfig
import id.my.jvm.katalogkursus.api.data.Pengguna
import id.my.jvm.katalogkursus.api.model.TokenResponse
import java.security.SecureRandom
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.08
 */

/**
 * Menerbitkan dan mencabut token.
 *
 * - Access token: JWT HS256 berumur pendek, diverifikasi tanpa database (stateless).
 * - Refresh token: string acak sekali pakai yang disimpan di server (rotasi, slide 50–55).
 * - Logout: jti access token masuk daftar cabut dan refresh token sesi dihapus.
 *
 * Penyimpanan di memori: semua sesi hilang saat server dimatikan. Cukup untuk latihan.
 */
class TokenService(
    private val config: AppConfig,
    private val jam: Clock = Clock.systemUTC(),
) {
    private val algoritma = Algorithm.HMAC256(config.jwtSecret)
    private val acak = SecureRandom()

    private data class Sesi(val penggunaId: Int, val sid: String, val kedaluwarsa: Instant)

    private val refreshTokens = ConcurrentHashMap<String, Sesi>()
    private val jtiDicabut = ConcurrentHashMap<String, Instant>()

    val verifier: JWTVerifier = (JWT.require(algoritma)
        .withIssuer(config.jwtIssuer)
        .withAudience(config.jwtAudience) as JWTVerifier.BaseVerification)
        .build(jam)

    fun terbitkan(pengguna: Pengguna, sid: String = UUID.randomUUID().toString()): TokenResponse {
        val sekarang = jam.instant()
        val access = JWT.create()
            .withIssuer(config.jwtIssuer)
            .withAudience(config.jwtAudience)
            .withSubject(pengguna.id.toString())
            .withClaim("name", pengguna.nama)
            .withClaim("role", "student")
            .withClaim(CLAIM_SID, sid)
            .withJWTId(UUID.randomUUID().toString())
            .withIssuedAt(sekarang)
            .withExpiresAt(sekarang.plusSeconds(config.accessTtlDetik))
            .sign(algoritma)
        val refresh = tokenAcak()
        refreshTokens[refresh] = Sesi(pengguna.id, sid, sekarang.plus(UMUR_REFRESH))
        bersihkan(sekarang)
        return TokenResponse(accessToken = access, refreshToken = refresh, expiresIn = config.accessTtlDetik)
    }

    /**
     * Menukar refresh token dengan pasangan token baru. Token lama langsung dihapus (sekali pakai),
     * jadi refresh token yang dicuri lalu dipakai ulang akan ditolak.
     * @return id pengguna & sid, atau null bila tidak valid.
     */
    fun pakaiRefresh(refreshToken: String): Pair<Int, String>? {
        val sesi = refreshTokens.remove(refreshToken) ?: return null
        if (sesi.kedaluwarsa.isBefore(jam.instant())) return null
        return sesi.penggunaId to sesi.sid
    }

    fun cabut(jti: String, kedaluwarsa: Instant, sid: String) {
        jtiDicabut[jti] = kedaluwarsa
        refreshTokens.entries.removeIf { it.value.sid == sid }
    }

    fun dicabut(jti: String?): Boolean = jti != null && jtiDicabut.containsKey(jti)

    /** Membuang catatan yang sudah tidak berguna agar memori tidak terus bertambah. */
    private fun bersihkan(sekarang: Instant) {
        refreshTokens.entries.removeIf { it.value.kedaluwarsa.isBefore(sekarang) }
        jtiDicabut.entries.removeIf { it.value.isBefore(sekarang) }
    }

    private fun tokenAcak(): String {
        val bytes = ByteArray(32).also(acak::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    companion object {
        const val CLAIM_SID = "sid"
        val UMUR_REFRESH: Duration = Duration.ofDays(7)
    }
}
