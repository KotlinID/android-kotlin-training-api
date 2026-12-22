package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.model.PendaftaranRequest
import id.my.jvm.katalogkursus.api.model.RefreshRequest
import id.my.jvm.katalogkursus.api.model.TokenResponse
import id.my.jvm.katalogkursus.api.routes.Health
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlin.test.Test
import kotlin.test.assertEquals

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

/** Data di MySQL tetap ada walau server di-restart (dulu, saat disimpan di memori, semuanya hilang). */
class PersistensiTest {

    @Test
    fun `health melaporkan database UP`() = ujiApi { client ->
        val respons = client.get("/health")
        assertEquals(HttpStatusCode.OK, respons.status)
        assertEquals(Health(status = "UP", database = "UP"), respons.body<Health>())
    }

    @Test
    fun `pendaftaran tetap tersimpan setelah server di-restart`() {
        val req = PendaftaranRequest("Peserta", "restart@contoh.id", "Pemula")
        ujiApi { client ->
            assertEquals(HttpStatusCode.Created, client.daftar(4, req).status)
        }
        // Aplikasi baru dengan database yang sama = server yang baru di-restart / di-deploy ulang.
        ujiApi(kosongkan = false) { client ->
            assertEquals(HttpStatusCode.Conflict, client.daftar(4, req).status)
        }
    }

    @Test
    fun `sesi login tetap berlaku setelah server di-restart, logout tetap dicabut`() {
        lateinit var token: TokenResponse
        lateinit var tokenLogout: TokenResponse
        ujiApi { client ->
            token = client.tokenValid()
            tokenLogout = client.tokenValid()
            assertEquals(HttpStatusCode.NoContent, client.post("/auth/logout") { bearerAuth(tokenLogout.accessToken) }.status)
        }
        ujiApi(kosongkan = false) { client ->
            assertEquals(HttpStatusCode.OK, client.get("/profil") { bearerAuth(token.accessToken) }.status)
            assertEquals(HttpStatusCode.OK, client.refresh(token.refreshToken).status)
            assertEquals(HttpStatusCode.Unauthorized, client.get("/profil") { bearerAuth(tokenLogout.accessToken) }.status)
            assertEquals(HttpStatusCode.Unauthorized, client.refresh(tokenLogout.refreshToken).status)
        }
    }

    private suspend fun io.ktor.client.HttpClient.daftar(id: Int, req: PendaftaranRequest) = post("/kursus/$id/pendaftaran") {
        contentType(ContentType.Application.Json)
        setBody(req)
    }

    private suspend fun io.ktor.client.HttpClient.refresh(refreshToken: String) = post("/auth/refresh") {
        contentType(ContentType.Application.Json)
        setBody(RefreshRequest(refreshToken))
    }
}
