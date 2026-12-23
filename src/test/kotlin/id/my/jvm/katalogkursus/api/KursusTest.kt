package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.model.ApiResponse
import id.my.jvm.katalogkursus.api.model.ErrorDto
import id.my.jvm.katalogkursus.api.model.KursusDto
import id.my.jvm.katalogkursus.api.model.PendaftaranRequest
import id.my.jvm.katalogkursus.api.model.PesertaDto
import id.my.jvm.katalogkursus.api.routes.Health
import id.my.jvm.katalogkursus.api.routes.InfoApi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.time.Duration
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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

    /** Email unik agar test tidak bergantung pada urutan (tabel pendaftaran dikosongkan per test). */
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
    fun `daftar peserta butuh login`() = ujiApi { client ->
        val respons = client.get("/kursus/2/pendaftaran")
        assertEquals(HttpStatusCode.Unauthorized, respons.status)
        assertEquals("TOKEN_TIDAK_VALID", respons.body<ErrorDto>().code)
    }

    @Test
    fun `daftar peserta per kursus, terbaru lebih dulu dan ber-pagination`() {
        val jam = JamUji()
        ujiApi(jam) { client ->
            val nama = listOf("Kenny", "Mawan", "Arafit")
            nama.forEach { n ->
                assertEquals(HttpStatusCode.Created, client.daftar(4, PendaftaranRequest(n, "${n.lowercase()}@contoh.id", "Menengah")).status)
                jam.maju(Duration.ofMinutes(5))
            }
            // Pendaftar kursus lain tidak ikut terhitung.
            client.daftar(5, PendaftaranRequest("Agil", "agil@contoh.id", "Pemula"))

            val token = client.tokenValid().accessToken
            val hal1 = client.get("/kursus/4/pendaftaran?size=2") { bearerAuth(token) }
                .body<ApiResponse<List<PesertaDto>>>()
            assertEquals(listOf("Arafit", "Mawan"), hal1.data!!.map { it.nama })
            assertEquals(Triple(1, 2, 3), hal1.meta!!.let { Triple(it.page, it.totalPages, it.total) })
            assertEquals("arafit@contoh.id", hal1.data.first().email)
            assertEquals("2026-12-23T00:10:00Z", hal1.data.first().terdaftarPada)

            val hal2 = client.get("/kursus/4/pendaftaran?page=2&size=2") { bearerAuth(token) }
                .body<ApiResponse<List<PesertaDto>>>()
            assertEquals(listOf("Kenny"), hal2.data!!.map { it.nama })
        }
    }

    @Test
    fun `daftar peserta kursus kosong dan kursus tidak ada`() = ujiApi { client ->
        val token = client.tokenValid().accessToken
        val kosong = client.get("/kursus/1/pendaftaran") { bearerAuth(token) }.body<ApiResponse<List<PesertaDto>>>()
        assertTrue(kosong.data!!.isEmpty())
        assertEquals(Triple(1, 1, 0), kosong.meta!!.let { Triple(it.page, it.totalPages, it.total) })

        val tidakAda = client.get("/kursus/99/pendaftaran") { bearerAuth(token) }
        assertEquals(HttpStatusCode.NotFound, tidakAda.status)
        assertEquals("TIDAK_DITEMUKAN", tidakAda.body<ErrorDto>().code)
    }

    @Test
    fun `info, health dan endpoint tak dikenal`() = ujiApi { client ->
        assertEquals(10, client.get("/").body<InfoApi>().endpoint.size)
        assertEquals("UP", client.get("/health").body<Health>().status)

        val tidakAda = client.get("/tidak-ada")
        assertEquals(HttpStatusCode.NotFound, tidakAda.status)
        assertEquals("TIDAK_DITEMUKAN", tidakAda.body<ErrorDto>().code)
    }
}
