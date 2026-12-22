package id.my.jvm.katalogkursus.api.plugins

import id.my.jvm.katalogkursus.api.model.ApiException
import id.my.jvm.katalogkursus.api.model.ErrorDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.respond

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.06
 */

/** Semua error dikirim dengan format [ErrorDto] agar aplikasi bisa menampilkan pesan yang ramah. */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ApiException> { call, e ->
            call.respond(HttpStatusCode.fromValue(e.status), ErrorDto(e.code, e.message, e.fields))
        }
        exception<BadRequestException> { call, _ ->
            // Body JSON rusak atau field wajib tidak ada.
            call.respond(HttpStatusCode.BadRequest, ErrorDto("BAD_REQUEST", "Body request tidak valid"))
        }
        exception<Throwable> { call, e ->
            call.application.environment.log.error("Error tak terduga", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorDto("SERVER_ERROR", "Terjadi kesalahan di server"))
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(status, ErrorDto("TIDAK_DITEMUKAN", "Endpoint ${call.request.httpMethod.value} ${call.request.path()} tidak ada"))
        }
        status(HttpStatusCode.MethodNotAllowed) { call, status ->
            call.respond(status, ErrorDto("METHOD_TIDAK_DIDUKUNG", "Method ${call.request.httpMethod.value} tidak didukung"))
        }
    }
}
