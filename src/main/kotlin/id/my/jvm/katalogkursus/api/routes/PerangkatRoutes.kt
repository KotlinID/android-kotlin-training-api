package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.data.PerangkatRepository
import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.plugins.AUTH_JWT
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable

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

@Serializable
data class PerangkatRequest(val token: String = "", val platform: String = "android", val model: String = "")

@Serializable
data class HapusPerangkatRequest(val token: String = "")

/**
 * Aplikasi mengirim token FCM setelah login dan di `onNewToken`, lalu menghapusnya saat logout.
 * Server cukup menyimpan token; pengiriman push lewat FCM HTTP v1 butuh service account (di luar latihan).
 */
fun Route.perangkatRoutes(perangkatRepository: PerangkatRepository) {
    authenticate(AUTH_JWT) {
        route("/perangkat") {
            post {
                val req = call.receive<PerangkatRequest>()
                val token = req.token.trim()
                val fields = buildMap {
                    if (token.isEmpty()) put("token", "Token FCM wajib diisi")
                    else if (token.length > 255) put("token", "Token FCM maksimal 255 karakter")
                    if (req.platform !in PLATFORM) put("platform", "Platform harus android")
                }
                if (fields.isNotEmpty()) throw ApiException(422, "VALIDASI", "Validasi gagal", fields)
                perangkatRepository.daftar(call.penggunaLogin(), token, req.platform, req.model.trim().take(100))
                call.respond(HttpStatusCode.NoContent)
            }

            delete {
                val token = call.receive<HapusPerangkatRequest>().token.trim()
                if (token.isEmpty()) {
                    throw ApiException(422, "VALIDASI", "Validasi gagal", mapOf("token" to "Token FCM wajib diisi"))
                }
                perangkatRepository.hapus(call.penggunaLogin(), token)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

private fun io.ktor.server.application.ApplicationCall.penggunaLogin(): Int =
    principal<JWTPrincipal>()!!.payload.subject.toInt()

private val PLATFORM = setOf("android")
