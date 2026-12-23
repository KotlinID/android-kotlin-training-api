package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.data.KursusRepository
import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.model.ApiResponse
import id.my.jvm.katalogkursus.api.model.Meta
import id.my.jvm.katalogkursus.api.model.PendaftaranRequest
import id.my.jvm.katalogkursus.api.plugins.AUTH_JWT
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.17
 */

/**
 * Katalog kursus & pendaftaran publik (tanpa login), sama seperti Sesi 2.
 * Daftar peserta berisi nama & email, jadi hanya untuk pengguna yang login (Bearer).
 */
fun Route.kursusRoutes(kursusRepository: KursusRepository) {
    route("/kursus") {
        get {
            call.respond(ApiResponse(data = kursusRepository.semua()))
        }

        post("/{id}/pendaftaran") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null || !kursusRepository.ada(id)) {
                throw ApiException(404, "TIDAK_DITEMUKAN", "Kursus tidak ditemukan")
            }
            val req = call.receive<PendaftaranRequest>()
            val fields = buildMap {
                if (req.nama.isBlank()) put("nama", "Nama wajib diisi")
                if (!EMAIL.matches(req.email.trim())) put("email", "Format email tidak valid")
                if (req.level !in KursusRepository.LEVEL) put("level", "Pilih Pemula, Menengah, atau Mahir")
            }
            if (fields.isNotEmpty()) throw ApiException(422, "VALIDASI", "Validasi gagal", fields)
            if (!kursusRepository.daftar(id, req)) {
                throw ApiException(409, "SUDAH_TERDAFTAR", "Email sudah terdaftar di kursus ini")
            }
            call.respond(HttpStatusCode.Created)
        }

        authenticate(AUTH_JWT) {
            get("/{id}/pendaftaran") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null || !kursusRepository.ada(id)) {
                    throw ApiException(404, "TIDAK_DITEMUKAN", "Kursus tidak ditemukan")
                }
                val page = call.request.queryParameters["page"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val size = call.request.queryParameters["size"]?.toIntOrNull()?.coerceIn(1, UKURAN_MAKS) ?: UKURAN_BAWAAN

                val hasil = kursusRepository.peserta(id, page, size)
                val totalPages = maxOf(1, (hasil.total + size - 1) / size)
                call.respond(ApiResponse(data = hasil.data, meta = Meta(page = page, totalPages = totalPages, total = hasil.total)))
            }
        }
    }
}

private const val UKURAN_BAWAAN = 10
private const val UKURAN_MAKS = 50

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
