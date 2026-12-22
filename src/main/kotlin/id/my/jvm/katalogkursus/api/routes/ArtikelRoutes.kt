package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.AppConfig
import id.my.jvm.katalogkursus.api.data.ArtikelRepository
import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.model.ApiResponse
import id.my.jvm.katalogkursus.api.model.ArtikelDto
import id.my.jvm.katalogkursus.api.model.Meta
import id.my.jvm.katalogkursus.api.plugins.AUTH_JWT
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import kotlinx.coroutines.delay

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.16
 */

/**
 * Artikel hanya untuk pengguna yang login (Bearer).
 *
 * Kata kunci simulasi untuk latihan error handling di aplikasi:
 * - `q=error500` → HTTP 500
 * - `q=timeout`  → respons ditahan lebih lama dari readTimeout OkHttp
 */
fun Route.artikelRoutes(config: AppConfig, artikelRepository: ArtikelRepository) {
    authenticate(AUTH_JWT) {
        route("/artikel") {
            get {
                val q = call.request.queryParameters["q"]?.trim().orEmpty()
                when (q) {
                    "error500" -> throw ApiException(500, "SERVER_ERROR", "Simulasi server error")
                    "timeout" -> {
                        delay(config.timeoutDetik * 1_000)
                        call.respond(ApiResponse(data = emptyList<ArtikelDto>()))
                        return@get
                    }
                }
                val page = call.request.queryParameters["page"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val size = call.request.queryParameters["size"]?.toIntOrNull()?.coerceIn(1, UKURAN_MAKS) ?: UKURAN_BAWAAN

                val hasil = artikelRepository.cari(q, page, size)
                val totalPages = maxOf(1, (hasil.total + size - 1) / size)
                call.respond(ApiResponse(data = hasil.data, meta = Meta(page = page, totalPages = totalPages, total = hasil.total)))
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                val artikel = id?.let { artikelRepository.cariId(it) }
                    ?: throw ApiException(404, "TIDAK_DITEMUKAN", "Artikel tidak ditemukan")
                call.respond(ApiResponse(data = artikel))
            }
        }
    }
}

private const val UKURAN_BAWAAN = 10
private const val UKURAN_MAKS = 50
