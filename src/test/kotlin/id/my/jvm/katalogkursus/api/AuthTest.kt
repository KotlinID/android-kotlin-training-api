package id.my.jvm.katalogkursus.api

import com.auth0.jwt.JWT
import id.my.jvm.katalogkursus.api.model.ErrorDto
import id.my.jvm.katalogkursus.api.model.ProfilDto
import id.my.jvm.katalogkursus.api.model.RefreshRequest
import id.my.jvm.katalogkursus.api.model.TokenResponse
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.21
 */

class AuthTest {

    @Test
    fun `login sukses menerbitkan JWT dengan klaim yang benar`() = ujiApi { client ->
        val respons = client.login(email = "Peserta@Contoh.id")
        assertEquals(HttpStatusCode.OK, respons.status)

        val token = respons.body<TokenResponse>()
        assertEquals("Bearer", token.tokenType)
        assertEquals(120, token.expiresIn)
        val jwt = JWT.decode(token.accessToken)
        assertEquals("HS256", jwt.algorithm)
        assertEquals("1", jwt.subject)
        assertEquals("katalog-kursus-api", jwt.issuer)
        assertEquals(listOf("katalog-kursus-android"), jwt.audience)
        assertEquals("Peserta Training", jwt.getClaim("name").asString())
        assertEquals(120, Duration.between(jwt.issuedAtAsInstant, jwt.expiresAtAsInstant).seconds)
    }

    @Test
    fun `lima akun latihan yopmail bisa login dan profilnya sesuai`() = ujiApi { client ->
        val akun = listOf("Kenny", "Mawan", "Arafit", "Agil", "Hendi")
        akun.forEachIndexed { i, nama ->
            val email = "${nama.lowercase()}@yopmail.com"
            val token = client.login(email = email, password = "0nePiece2026!").body<TokenResponse>()
            assertEquals((i + 2).toString(), JWT.decode(token.accessToken).subject)
            val profil = client.get("/profil") { bearerAuth(token.accessToken) }.body<ProfilDto>()
            assertEquals(Triple(i + 2, nama, email), Triple(profil.id, profil.nama, profil.email))
        }
    }

    @Test
    fun `field kosong menghasilkan 422 per field`() = ujiApi { client ->
        val respons = client.login(email = " ", password = "")
        assertEquals(HttpStatusCode.UnprocessableEntity, respons.status)
        val error = respons.body<ErrorDto>()
        assertEquals("VALIDASI", error.code)
        assertEquals(setOf("email", "password"), error.fields.keys)
    }

    @Test
    fun `email belum terdaftar menghasilkan 422 di field email`() = ujiApi { client ->
        val error = client.login(email = "baru@contoh.id").body<ErrorDto>()
        assertEquals(mapOf("email" to "Email belum terdaftar"), error.fields)
    }

    @Test
    fun `password salah menghasilkan 401 KREDENSIAL_SALAH`() = ujiApi { client ->
        val respons = client.login(password = "salahsalah")
        assertEquals(HttpStatusCode.Unauthorized, respons.status)
        assertEquals("KREDENSIAL_SALAH", respons.body<ErrorDto>().code)
    }

    @Test
    fun `body bukan JSON menghasilkan 400`() = ujiApi { client ->
        val respons = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("bukan json")
        }
        assertEquals(HttpStatusCode.BadRequest, respons.status)
        assertEquals("BAD_REQUEST", respons.body<ErrorDto>().code)
    }

    @Test
    fun `profil butuh token yang valid`() = ujiApi { client ->
        val token = client.tokenValid()

        val tanpaToken = client.get("/profil")
        assertEquals(HttpStatusCode.Unauthorized, tanpaToken.status)
        assertEquals("TOKEN_TIDAK_VALID", tanpaToken.body<ErrorDto>().code)

        assertEquals(HttpStatusCode.Unauthorized, client.get("/profil") { bearerAuth(token.accessToken + "x") }.status)

        val profil = client.get("/profil") { bearerAuth(token.accessToken) }.body<ProfilDto>()
        assertEquals(ProfilDto(id = 1, nama = "Peserta Training", email = "peserta@contoh.id"), profil)
    }

    @Test
    fun `access token kedaluwarsa ditolak lalu refresh memberi token baru`() {
        val jam = JamUji()
        ujiApi(jam) { client ->
            val token = client.tokenValid()
            jam.maju(Duration.ofSeconds(121))

            assertEquals(HttpStatusCode.Unauthorized, client.get("/profil") { bearerAuth(token.accessToken) }.status)

            val baru = client.refresh(token.refreshToken)
            assertEquals(HttpStatusCode.OK, baru.status)
            val tokenBaru = baru.body<TokenResponse>()
            assertNotEquals(token.refreshToken, tokenBaru.refreshToken)
            assertEquals(HttpStatusCode.OK, client.get("/profil") { bearerAuth(tokenBaru.accessToken) }.status)
        }
    }

    @Test
    fun `refresh token hanya bisa dipakai sekali`() = ujiApi { client ->
        val token = client.tokenValid()
        assertEquals(HttpStatusCode.OK, client.refresh(token.refreshToken).status)

        val ulang = client.refresh(token.refreshToken)
        assertEquals(HttpStatusCode.Unauthorized, ulang.status)
        assertEquals("REFRESH_TIDAK_VALID", ulang.body<ErrorDto>().code)
    }

    @Test
    fun `logout mencabut access token dan refresh token sesi`() = ujiApi { client ->
        val token = client.tokenValid()
        val sesiLain = client.tokenValid()

        assertEquals(HttpStatusCode.NoContent, client.post("/auth/logout") { bearerAuth(token.accessToken) }.status)

        assertEquals(HttpStatusCode.Unauthorized, client.get("/profil") { bearerAuth(token.accessToken) }.status)
        assertEquals(HttpStatusCode.Unauthorized, client.refresh(token.refreshToken).status)
        // Sesi (login) lain tidak ikut keluar.
        assertEquals(HttpStatusCode.OK, client.get("/profil") { bearerAuth(sesiLain.accessToken) }.status)
    }

    private suspend fun io.ktor.client.HttpClient.refresh(refreshToken: String) = post("/auth/refresh") {
        contentType(ContentType.Application.Json)
        setBody(RefreshRequest(refreshToken))
    }
}
