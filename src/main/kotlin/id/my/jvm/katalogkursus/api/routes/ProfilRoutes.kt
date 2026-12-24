package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.data.FotoProfilRepository
import id.my.jvm.katalogkursus.api.data.PenggunaRepository
import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.model.ProfilDto
import id.my.jvm.katalogkursus.api.plugins.AUTH_JWT
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import java.io.IOException
import java.time.Instant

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

/**
 * Profil pengguna yang login dan foto profilnya (praktik Sesi 5).
 * Foto hanya bisa diambil dengan Bearer token: aplikasi memuatnya lewat OkHttp yang sama dengan Retrofit.
 */
fun Route.profilRoutes(penggunaRepository: PenggunaRepository, fotoRepository: FotoProfilRepository) {
    authenticate(AUTH_JWT) {
        route("/profil") {
            get {
                val id = call.penggunaId()
                val pengguna = penggunaRepository.cariId(id)
                    ?: throw ApiException(404, "TIDAK_DITEMUKAN", "Pengguna tidak ditemukan")
                val versi = fotoRepository.versi(id)
                call.respond(ProfilDto(pengguna.id, pengguna.nama, pengguna.email, avatarUrl(versi)))
            }

            post("/foto") {
                val id = call.penggunaId()
                val pengguna = penggunaRepository.cariId(id)
                    ?: throw ApiException(404, "TIDAK_DITEMUKAN", "Pengguna tidak ditemukan")
                val (konten, tipe) = call.terimaFoto()
                val versi = fotoRepository.simpan(id, konten, tipe)
                call.respond(ProfilDto(pengguna.id, pengguna.nama, pengguna.email, avatarUrl(versi)))
            }

            get("/foto") {
                val foto = fotoRepository.ambil(call.penggunaId())
                    ?: throw ApiException(404, "TIDAK_DITEMUKAN", "Foto profil belum diunggah")
                // URL berubah setiap upload (?v=...), jadi cache boleh lama; private karena butuh login.
                call.response.header(HttpHeaders.CacheControl, "private, max-age=86400")
                call.respondBytes(foto.konten, ContentType.parse(foto.tipe))
            }
        }
    }
}

private fun ApplicationCall.penggunaId(): Int = principal<JWTPrincipal>()!!.payload.subject.toInt()

/** Relatif terhadap base URL agar sama untuk server lokal & produksi; `v` memecah cache saat foto diganti. */
private fun avatarUrl(versi: Instant?): String? = versi?.let { "profil/foto?v=${it.toEpochMilli()}" }

/**
 * Membaca part `foto` dari multipart. Tipe dicek dari isi file (magic bytes), bukan hanya header
 * Content-Type yang bisa diisi sembarang oleh klien.
 */
private suspend fun ApplicationCall.terimaFoto(): Pair<ByteArray, String> {
    var hasil: Pair<ByteArray, String>? = null
    var terlaluBesar = false
    try {
        // Batas per part sedikit di atas 2 MB; part yang jauh lebih besar langsung dihentikan Ktor (IOException).
        receiveMultipart(formFieldLimit = FOTO_MAKS_BYTE * 2).forEachPart { part ->
            if (part is PartData.FileItem && part.name == "foto" && hasil == null && !terlaluBesar) {
                val bytes = part.provider().readRemaining(FOTO_MAKS_BYTE + 1).readByteArray()
                if (bytes.size > FOTO_MAKS_BYTE) terlaluBesar = true
                else hasil = bytes to (tipeGambar(bytes) ?: "")
            }
            part.dispose()
        }
    } catch (_: IOException) {
        terlaluBesar = true
    }
    if (terlaluBesar) throw ApiException(413, "FOTO_TERLALU_BESAR", "Ukuran foto maksimal 2 MB")
    val (bytes, tipe) = hasil
        ?: throw ApiException(422, "VALIDASI", "Validasi gagal", mapOf("foto" to "File foto wajib diunggah"))
    if (tipe.isEmpty()) throw ApiException(415, "TIPE_TIDAK_DIDUKUNG", "Foto harus berformat JPEG, PNG, atau WebP")
    return bytes to tipe
}

internal fun tipeGambar(b: ByteArray): String? = when {
    b.size >= 3 && b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte() && b[2] == 0xFF.toByte() -> "image/jpeg"
    b.size >= 8 && b.copyOfRange(0, 8).contentEquals(PNG) -> "image/png"
    b.size >= 12 && String(b, 0, 4, Charsets.US_ASCII) == "RIFF" && String(b, 8, 4, Charsets.US_ASCII) == "WEBP" -> "image/webp"
    else -> null
}

private val PNG = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

internal const val FOTO_MAKS_BYTE = 2L * 1024 * 1024
