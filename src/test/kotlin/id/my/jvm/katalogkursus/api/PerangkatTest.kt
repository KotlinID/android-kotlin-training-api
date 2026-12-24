package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.data.PerangkatRepository
import id.my.jvm.katalogkursus.api.model.ErrorDto
import id.my.jvm.katalogkursus.api.model.TokenResponse
import id.my.jvm.katalogkursus.api.routes.HapusPerangkatRequest
import id.my.jvm.katalogkursus.api.routes.PerangkatRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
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
 * Date: 25/12/26
 * Time: 04.56
 */

class PerangkatTest {
    private val repo = PerangkatRepository(DbUji.db, JamUji())

    @Test
    fun `tanpa token login ditolak 401`() = ujiApi { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.daftar(null, PerangkatRequest("fcm-1")).status)
        assertEquals(HttpStatusCode.Unauthorized, client.hapus(null, "fcm-1").status)
    }

    @Test
    fun `daftar menyimpan token dan daftar ulang tidak menggandakan`() = ujiApi { client ->
        val akses = client.tokenValid().accessToken
        assertEquals(HttpStatusCode.NoContent, client.daftar(akses, PerangkatRequest("fcm-1", model = "Pixel 9")).status)
        assertEquals(HttpStatusCode.NoContent, client.daftar(akses, PerangkatRequest("fcm-1", model = "Pixel 9 Pro")).status)
        client.daftar(akses, PerangkatRequest("fcm-2", model = "Tablet"))

        val milik = repo.milik(1).sortedBy { it.token }
        assertEquals(listOf("fcm-1" to "Pixel 9 Pro", "fcm-2" to "Tablet"), milik.map { it.token to it.model })
    }

    @Test
    fun `token yang sama pindah ke akun yang terakhir login`() = ujiApi { client ->
        client.daftar(client.tokenValid().accessToken, PerangkatRequest("fcm-hp"))
        val kenny = client.login("kenny@yopmail.com", "0nePiece2026!").body<TokenResponse>().accessToken
        client.daftar(kenny, PerangkatRequest("fcm-hp"))

        assertEquals(emptyList(), repo.milik(1))
        assertEquals(listOf("fcm-hp"), repo.milik(2).map { it.token })
    }

    @Test
    fun `hapus hanya token milik sendiri dan idempoten`() = ujiApi { client ->
        val peserta = client.tokenValid().accessToken
        client.daftar(peserta, PerangkatRequest("fcm-1"))
        val kenny = client.login("kenny@yopmail.com", "0nePiece2026!").body<TokenResponse>().accessToken

        assertEquals(HttpStatusCode.NoContent, client.hapus(kenny, "fcm-1").status)
        assertEquals(listOf("fcm-1"), repo.milik(1).map { it.token })

        assertEquals(HttpStatusCode.NoContent, client.hapus(peserta, "fcm-1").status)
        assertEquals(HttpStatusCode.NoContent, client.hapus(peserta, "fcm-1").status)
        assertEquals(emptyList(), repo.milik(1))
    }

    @Test
    fun `token kosong dan platform asing menghasilkan 422 per field`() = ujiApi { client ->
        val akses = client.tokenValid().accessToken
        val respons = client.daftar(akses, PerangkatRequest(" ", platform = "ios"))
        assertEquals(HttpStatusCode.UnprocessableEntity, respons.status)
        assertEquals(setOf("token", "platform"), respons.body<ErrorDto>().fields.keys)
        assertEquals(HttpStatusCode.UnprocessableEntity, client.hapus(akses, "").status)
    }

    private suspend fun HttpClient.daftar(akses: String?, req: PerangkatRequest) = post("/perangkat") {
        akses?.let { bearerAuth(it) }
        contentType(ContentType.Application.Json)
        setBody(req)
    }

    private suspend fun HttpClient.hapus(akses: String?, token: String) = delete("/perangkat") {
        akses?.let { bearerAuth(it) }
        contentType(ContentType.Application.Json)
        setBody(HapusPerangkatRequest(token))
    }
}
