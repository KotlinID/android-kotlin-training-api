package id.my.jvm.katalogkursus.api.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import id.my.jvm.katalogkursus.api.AppConfig
import id.my.jvm.katalogkursus.api.data.Db
import id.my.jvm.katalogkursus.api.data.Pengguna
import id.my.jvm.katalogkursus.api.data.RefreshTokenTable
import id.my.jvm.katalogkursus.api.data.TokenDicabutTable
import id.my.jvm.katalogkursus.api.data.keDb
import id.my.jvm.katalogkursus.api.data.keInstant
import id.my.jvm.katalogkursus.api.model.TokenResponse
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectAll
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID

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
 * - Refresh token: string acak sekali pakai (rotasi, slide 50–55). Di tabel `refresh_token` hanya
 *   disimpan hash SHA-256-nya, jadi isi tabel yang bocor tidak bisa dipakai sebagai token.
 * - Logout: jti access token masuk tabel `token_dicabut` dan refresh token sesi dihapus.
 *
 * Semua tersimpan di MySQL, jadi sesi tetap berlaku walau server di-restart atau di-deploy ulang.
 */
class TokenService(
    private val config: AppConfig,
    private val db: Db,
    private val jam: Clock = Clock.systemUTC(),
) {
    private val algoritma = Algorithm.HMAC256(config.jwtSecret)
    private val acak = SecureRandom()

    val verifier: JWTVerifier = (JWT.require(algoritma)
        .withIssuer(config.jwtIssuer)
        .withAudience(config.jwtAudience) as JWTVerifier.BaseVerification)
        .build(jam)

    suspend fun terbitkan(pengguna: Pengguna, sid: String = UUID.randomUUID().toString()): TokenResponse {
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
        db.query {
            RefreshTokenTable.insert {
                it[tokenHash] = sha256(refresh)
                it[penggunaId] = pengguna.id
                it[this.sid] = sid
                it[kedaluwarsa] = sekarang.plus(UMUR_REFRESH).keDb()
            }
            // Buang catatan yang sudah tidak berguna agar tabel tidak terus membesar.
            RefreshTokenTable.deleteWhere { kedaluwarsa less sekarang.keDb() }
            TokenDicabutTable.deleteWhere { kedaluwarsa less sekarang.keDb() }
        }
        return TokenResponse(accessToken = access, refreshToken = refresh, expiresIn = config.accessTtlDetik)
    }

    /**
     * Menukar refresh token dengan pasangan token baru. Baris token lama langsung dihapus (sekali pakai);
     * hanya request yang berhasil menghapusnya yang boleh lanjut, jadi token yang dipakai dua kali
     * bersamaan pun hanya diterima sekali.
     * @return id pengguna & sid, atau null bila tidak valid.
     */
    suspend fun pakaiRefresh(refreshToken: String): Pair<Int, String>? = db.query {
        val hash = sha256(refreshToken)
        val baris = RefreshTokenTable.selectAll().where { RefreshTokenTable.tokenHash eq hash }.singleOrNull()
            ?: return@query null
        val terhapus = RefreshTokenTable.deleteWhere { tokenHash eq hash }
        if (terhapus == 0 || baris[RefreshTokenTable.kedaluwarsa].keInstant().isBefore(jam.instant())) null
        else baris[RefreshTokenTable.penggunaId] to baris[RefreshTokenTable.sid]
    }

    suspend fun cabut(jti: String, kedaluwarsa: Instant, sid: String) {
        db.query {
            TokenDicabutTable.insertIgnore {
                it[this.jti] = jti
                it[this.kedaluwarsa] = kedaluwarsa.keDb()
            }
            RefreshTokenTable.deleteWhere { this.sid eq sid }
        }
    }

    suspend fun dicabut(jti: String?): Boolean = jti != null && db.query {
        !TokenDicabutTable.selectAll().where { TokenDicabutTable.jti eq jti }.empty()
    }

    private fun tokenAcak(): String {
        val bytes = ByteArray(32).also(acak::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun sha256(teks: String): String =
        MessageDigest.getInstance("SHA-256").digest(teks.toByteArray()).toHexString()

    companion object {
        const val CLAIM_SID = "sid"
        val UMUR_REFRESH: Duration = Duration.ofDays(7)
    }
}
