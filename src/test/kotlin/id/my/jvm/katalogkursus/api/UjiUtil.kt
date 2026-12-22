package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.auth.TokenService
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

fun ujiApi(jam: JamUji = JamUji(), blok: suspend ApplicationTestBuilder.(HttpClient) -> Unit) = testApplication {
    application { module(CONFIG_UJI, TokenService(CONFIG_UJI, jam)) }
    val client = createClient { install(ContentNegotiation) { json(ApiJson) } }
    blok(client)
}

suspend fun HttpClient.login(
    email: String = "peserta@contoh.id",
    password: String = "rahasia123",
) = post("/auth/login") {
    contentType(ContentType.Application.Json)
    setBody(LoginRequest(email, password))
}

suspend fun HttpClient.tokenValid(): TokenResponse = login().body()
