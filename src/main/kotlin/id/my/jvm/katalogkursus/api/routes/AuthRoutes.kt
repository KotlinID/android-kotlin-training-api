package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.auth.Password
import id.my.jvm.katalogkursus.api.auth.TokenService
import id.my.jvm.katalogkursus.api.data.PenggunaRepository
import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.model.LoginRequest
import id.my.jvm.katalogkursus.api.model.ProfilDto
import id.my.jvm.katalogkursus.api.model.RefreshRequest
import id.my.jvm.katalogkursus.api.plugins.AUTH_JWT
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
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
 * Time: 04.10
 */

fun Route.authRoutes(tokenService: TokenService, penggunaRepository: PenggunaRepository) {
    route("/auth") {
        post("/login") {
            val req = call.receive<LoginRequest>()
            val fields = buildMap {
                if (req.email.isBlank()) put("email", "Email wajib diisi")
                if (req.password.isBlank()) put("password", "Password wajib diisi")
            }
            if (fields.isNotEmpty()) throw ApiException(422, "VALIDASI", "Validasi gagal", fields)

            val pengguna = penggunaRepository.cariEmail(req.email)
                ?: throw ApiException(422, "VALIDASI", "Validasi gagal", mapOf("email" to "Email belum terdaftar"))
            if (!Password.cocok(req.password, pengguna.passwordHash)) {
                throw ApiException(401, "KREDENSIAL_SALAH", "Email atau password salah")
            }
            call.respond(tokenService.terbitkan(pengguna))
        }

        post("/refresh") {
            val req = call.receive<RefreshRequest>()
            val (penggunaId, sid) = tokenService.pakaiRefresh(req.refreshToken)
                ?: throw ApiException(401, "REFRESH_TIDAK_VALID", "Sesi berakhir, silakan login kembali")
            val pengguna = penggunaRepository.cariId(penggunaId)
                ?: throw ApiException(401, "REFRESH_TIDAK_VALID", "Sesi berakhir, silakan login kembali")
            call.respond(tokenService.terbitkan(pengguna, sid))
        }

        authenticate(AUTH_JWT) {
            post("/logout") {
                val token = call.principal<JWTPrincipal>()!!.payload
                tokenService.cabut(
                    jti = token.id,
                    kedaluwarsa = token.expiresAtAsInstant,
                    sid = token.getClaim(TokenService.CLAIM_SID).asString(),
                )
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }

    authenticate(AUTH_JWT) {
        get("/profil") {
            val id = call.principal<JWTPrincipal>()!!.payload.subject.toInt()
            val pengguna = penggunaRepository.cariId(id)
                ?: throw ApiException(404, "TIDAK_DITEMUKAN", "Pengguna tidak ditemukan")
            call.respond(ProfilDto(id = pengguna.id, nama = pengguna.nama, email = pengguna.email))
        }
    }
}
