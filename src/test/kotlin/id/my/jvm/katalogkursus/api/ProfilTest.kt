package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.model.ErrorDto
import id.my.jvm.katalogkursus.api.model.ProfilDto
import id.my.jvm.katalogkursus.api.model.TokenResponse
import id.my.jvm.katalogkursus.api.routes.FOTO_MAKS_BYTE
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 04.52
 */

class ProfilTest {

    @Test
    fun `tanpa token upload dan ambil foto ditolak 401`() = ujiApi { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.unggah(null, JPEG).status)
        assertEquals(HttpStatusCode.Unauthorized, client.get("/profil/foto").status)
    }

    @Test
    fun `upload foto mengisi avatar_url dan foto bisa diambil kembali`() {
        val jam = JamUji()
        ujiApi(jam) { client ->
            val token = client.tokenValid().accessToken
            val awal = client.get("/profil") { bearerAuth(token) }.body<ProfilDto>()
            assertNull(awal.avatarUrl)
            assertEquals(HttpStatusCode.NotFound, client.get("/profil/foto") { bearerAuth(token) }.status)

            val respons = client.unggah(token, JPEG)
            assertEquals(HttpStatusCode.OK, respons.status)
            val profil = respons.body<ProfilDto>()
            assertEquals("profil/foto?v=${jam.sekarang.toEpochMilli()}", profil.avatarUrl)
            assertEquals(profil.avatarUrl, client.get("/profil") { bearerAuth(token) }.body<ProfilDto>().avatarUrl)

            val foto = client.get("/profil/foto") { bearerAuth(token) }
            assertEquals(HttpStatusCode.OK, foto.status)
            assertEquals(ContentType.Image.JPEG, foto.contentType()?.withoutParameters())
            assertContentEquals(JPEG, foto.readRawBytes())

            // Upload ulang menimpa foto lama dan mengganti versi URL (cache aplikasi ikut diperbarui).
            jam.maju(Duration.ofMinutes(1))
            val baru = client.unggah(token, PNG, "image/png").body<ProfilDto>()
            assertNotEquals(profil.avatarUrl, baru.avatarUrl)
            val fotoBaru = client.get("/profil/foto") { bearerAuth(token) }
            assertEquals(ContentType.Image.PNG, fotoBaru.contentType()?.withoutParameters())
        }
    }

    @Test
    fun `foto milik pengguna lain tidak tertukar`() = ujiApi { client ->
        val peserta = client.tokenValid().accessToken
        client.unggah(peserta, JPEG)
        val kenny = client.login("kenny@yopmail.com", "0nePiece2026!").body<TokenResponse>().accessToken
        assertEquals(HttpStatusCode.NotFound, client.get("/profil/foto") { bearerAuth(kenny) }.status)
    }

    @Test
    fun `bukan gambar ditolak 415 meski Content-Type mengaku image`() = ujiApi { client ->
        val token = client.tokenValid().accessToken
        val respons = client.unggah(token, "bukan gambar".toByteArray(), "image/jpeg")
        assertEquals(HttpStatusCode.UnsupportedMediaType, respons.status)
        assertEquals("TIPE_TIDAK_DIDUKUNG", respons.body<ErrorDto>().code)
    }

    @Test
    fun `foto lebih dari 2 MB ditolak 413`() = ujiApi { client ->
        val token = client.tokenValid().accessToken
        val besar = JPEG + ByteArray(FOTO_MAKS_BYTE.toInt())
        val respons = client.unggah(token, besar)
        assertEquals(HttpStatusCode.PayloadTooLarge, respons.status)
        assertEquals("FOTO_TERLALU_BESAR", respons.body<ErrorDto>().code)
    }

    @Test
    fun `tanpa part foto menghasilkan 422`() = ujiApi { client ->
        val token = client.tokenValid().accessToken
        val respons = client.submitFormWithBinaryData("/profil/foto", formData { append("catatan", "kosong") }) {
            bearerAuth(token)
        }
        assertEquals(HttpStatusCode.UnprocessableEntity, respons.status)
        assertEquals(setOf("foto"), respons.body<ErrorDto>().fields.keys)
    }

    private suspend fun HttpClient.unggah(token: String?, isi: ByteArray, tipe: String = "image/jpeg") =
        submitFormWithBinaryData(
            "/profil/foto",
            formData {
                append(
                    "foto", isi,
                    Headers.build {
                        append(HttpHeaders.ContentType, tipe)
                        append(HttpHeaders.ContentDisposition, "filename=\"foto.jpg\"")
                    },
                )
            },
        ) { token?.let { bearerAuth(it) } }

    private companion object {
        val JPEG = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 1, 2, 3, 4)
        val PNG = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 9, 9)
    }
}
