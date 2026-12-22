package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.model.ApiResponse
import id.my.jvm.katalogkursus.api.model.ErrorDto
import id.my.jvm.katalogkursus.api.model.KursusDto
import id.my.jvm.katalogkursus.api.model.PendaftaranRequest
import id.my.jvm.katalogkursus.api.routes.Health
import id.my.jvm.katalogkursus.api.routes.InfoApi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.util.UUID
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
 * Time: 04.23
 */

class KursusTest {

    /** Data pendaftaran disimpan di memori bersama; email unik agar test tidak saling memengaruhi. */
    private fun emailUnik() = "uji-${UUID.randomUUID()}@contoh.id"

    private suspend fun HttpClient.daftar(id: Int, req: PendaftaranRequest) = post("/kursus/$id/pendaftaran") {
        contentType(ContentType.Application.Json)
        setBody(req)
    }

    @Test
    fun `katalog kursus publik tanpa login`() = ujiApi { client ->
        val respons = client.get("/kursus")
        assertEquals(HttpStatusCode.OK, respons.status)
        val kursus = respons.body<ApiResponse<List<KursusDto>>>().data!!
        assertEquals(10, kursus.size)
        assertEquals("Dasar Pemrograman Kotlin", kursus.first().judul)
    }

    @Test
    fun `pendaftaran pertama 201, email sama 409`() = ujiApi { client ->
        val email = emailUnik()
        assertEquals(HttpStatusCode.Created, client.daftar(2, PendaftaranRequest("Hendi", email, "Pemula")).status)

        val ulang = client.daftar(2, PendaftaranRequest("Hendi", email.uppercase(), "Mahir"))
        assertEquals(HttpStatusCode.Conflict, ulang.status)
        assertEquals("SUDAH_TERDAFTAR", ulang.body<ErrorDto>().code)

        // Email yang sama boleh mendaftar di kursus lain.
        assertEquals(HttpStatusCode.Created, client.daftar(3, PendaftaranRequest("Hendi", email, "Pemula")).status)
    }

    @Test
    fun `kursus tidak ada 404`() = ujiApi { client ->
        val respons = client.daftar(99, PendaftaranRequest("Hendi", emailUnik(), "Pemula"))
        assertEquals(HttpStatusCode.NotFound, respons.status)
    }

    @Test
    fun `isian tidak valid 422 per field`() = ujiApi { client ->
        val respons = client.daftar(1, PendaftaranRequest(" ", "bukan-email", "Dewa"))
        assertEquals(HttpStatusCode.UnprocessableEntity, respons.status)
        assertEquals(setOf("nama", "email", "level"), respons.body<ErrorDto>().fields.keys)
    }

    @Test
    fun `info, health dan endpoint tak dikenal`() = ujiApi { client ->
        assertEquals(8, client.get("/").body<InfoApi>().endpoint.size)
        assertEquals("UP", client.get("/health").body<Health>().status)

        val tidakAda = client.get("/tidak-ada")
        assertEquals(HttpStatusCode.NotFound, tidakAda.status)
        assertEquals("TIDAK_DITEMUKAN", tidakAda.body<ErrorDto>().code)
    }
}
