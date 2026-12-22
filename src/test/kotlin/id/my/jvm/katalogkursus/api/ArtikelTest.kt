package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.model.ApiResponse
import id.my.jvm.katalogkursus.api.model.ArtikelDto
import id.my.jvm.katalogkursus.api.model.ErrorDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import java.time.Instant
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
 * Time: 04.22
 */

class ArtikelTest {

    private suspend fun HttpClient.artikel(url: String) = get(url) { bearerAuth(tokenValid().accessToken) }

    @Test
    fun `artikel butuh login`() = ujiApi { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/artikel").status)
    }

    @Test
    fun `halaman pertama berisi 10 artikel terbaru dan meta pagination`() = ujiApi { client ->
        val respons = client.artikel("/artikel?page=1&size=10").body<ApiResponse<List<ArtikelDto>>>()

        assertEquals(10, respons.data!!.size)
        assertEquals((1..10).toList(), respons.data.map { it.id })
        assertEquals(1, respons.meta!!.page)
        assertEquals(5, respons.meta.totalPages)
        assertEquals(48, respons.meta.total)
        val tanggal = respons.data.map { Instant.parse(it.publishedAt) }
        assertEquals(tanggal.sortedDescending(), tanggal)
    }

    @Test
    fun `halaman terakhir berisi sisa artikel`() = ujiApi { client ->
        val respons = client.artikel("/artikel?page=5&size=10").body<ApiResponse<List<ArtikelDto>>>()
        assertEquals((41..48).toList(), respons.data!!.map { it.id })
    }

    @Test
    fun `size dibatasi maksimal 50 dan page minimal 1`() = ujiApi { client ->
        val respons = client.artikel("/artikel?page=0&size=1000").body<ApiResponse<List<ArtikelDto>>>()
        assertEquals(48, respons.data!!.size)
        assertEquals(1, respons.meta!!.page)
    }

    @Test
    fun `pencarian tidak peka huruf besar kecil`() = ujiApi { client ->
        val respons = client.artikel("/artikel?q=COMPOSE").body<ApiResponse<List<ArtikelDto>>>()
        assertEquals(8, respons.meta!!.total)
        assertTrue(respons.data!!.all { it.judul.contains("Compose") })
    }

    @Test
    fun `pencarian tanpa hasil tetap 200 dengan data kosong`() = ujiApi { client ->
        val respons = client.artikel("/artikel?q=cobol").body<ApiResponse<List<ArtikelDto>>>()
        assertEquals(emptyList(), respons.data)
        assertEquals(0, respons.meta!!.total)
    }

    @Test
    fun `simulasi error500`() = ujiApi { client ->
        val respons = client.artikel("/artikel?q=error500")
        assertEquals(HttpStatusCode.InternalServerError, respons.status)
        assertEquals("SERVER_ERROR", respons.body<ErrorDto>().code)
    }

    @Test
    fun `simulasi timeout menahan respons`() = ujiApi { client ->
        val token = client.tokenValid()
        val mulai = System.nanoTime()
        val respons = client.get("/artikel?q=timeout") { bearerAuth(token.accessToken) }
        val durasiMs = (System.nanoTime() - mulai) / 1_000_000
        assertEquals(HttpStatusCode.OK, respons.status)
        assertTrue(durasiMs >= 1_000, "respons seharusnya ditahan ±1 detik, ternyata $durasiMs ms")
    }

    @Test
    fun `detail artikel 200 dan 404`() = ujiApi { client ->
        val ada = client.artikel("/artikel/7").body<ApiResponse<ArtikelDto>>()
        assertEquals("Mengenal Retrofit dari Nol", ada.data!!.judul)

        val tidakAda = client.artikel("/artikel/999")
        assertEquals(HttpStatusCode.NotFound, tidakAda.status)
        assertEquals("TIDAK_DITEMUKAN", tidakAda.body<ErrorDto>().code)
    }
}
