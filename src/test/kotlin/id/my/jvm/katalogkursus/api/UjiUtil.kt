package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.data.Db
import id.my.jvm.katalogkursus.api.model.LoginRequest
import id.my.jvm.katalogkursus.api.model.TokenResponse
import id.my.jvm.katalogkursus.api.plugins.ApiJson
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.testcontainers.mysql.MySQLContainer

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.20
 */

/** Jam yang bisa dimajukan, untuk menguji token kedaluwarsa tanpa menunggu. */
class JamUji(var sekarang: Instant = Instant.parse("2026-12-23T00:00:00Z")) : Clock() {
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId?): Clock = this
    override fun instant(): Instant = sekarang
    fun maju(durasi: Duration) {
        sekarang = sekarang.plus(durasi)
    }
}

/** Konfigurasi uji: tanpa latensi dan simulasi timeout yang singkat. */
val CONFIG_UJI = AppConfig(latensiMs = 0, timeoutDetik = 1, accessTtlDetik = 120)

/**
 * MySQL sungguhan (versi yang sama dengan produksi) di container Docker lewat Testcontainers.
 * Satu container untuk semua test; skema & data awal dibuat Flyway, sama seperti saat server start.
 */
object DbUji {
    private val mysql = MySQLContainer("mysql:26.10").apply { start() }

    val db: Db = Db.hubungkan(CONFIG_UJI.copy(dbUrl = mysql.jdbcUrl, dbUser = mysql.username, dbPassword = mysql.password))

    /** Data awal (pengguna, artikel, kursus) dibiarkan; data yang ditulis test dihapus. */
    fun kosongkan() = runBlocking {
        db.query {
            exec("DELETE FROM pendaftaran")
            exec("DELETE FROM refresh_token")
            exec("DELETE FROM token_dicabut")
            exec("DELETE FROM foto_profil")
            exec("DELETE FROM perangkat")
        }
    }
}

/**
 * @param kosongkan false untuk mensimulasikan server yang di-restart: data dari [ujiApi] sebelumnya tetap ada.
 */
fun ujiApi(
    jam: JamUji = JamUji(),
    kosongkan: Boolean = true,
    blok: suspend ApplicationTestBuilder.(HttpClient) -> Unit,
) {
    // Di luar testApplication: start container & migrasi pertama bisa > 1 menit (batas waktu runTest).
    if (kosongkan) DbUji.kosongkan() else DbUji.db
    testApplication {
        application { module(CONFIG_UJI, DbUji.db, jam) }
        val client = createClient { install(ContentNegotiation) { json(ApiJson) } }
        blok(client)
    }
}

suspend fun HttpClient.login(
    email: String = "peserta@contoh.id",
    password: String = "rahasia123",
) = post("/auth/login") {
    contentType(ContentType.Application.Json)
    setBody(LoginRequest(email, password))
}

suspend fun HttpClient.tokenValid(): TokenResponse = login().body()
