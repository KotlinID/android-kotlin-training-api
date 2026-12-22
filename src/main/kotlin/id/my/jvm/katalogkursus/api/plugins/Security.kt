package id.my.jvm.katalogkursus.api.plugins

import id.my.jvm.katalogkursus.api.auth.TokenService
import id.my.jvm.katalogkursus.api.model.ErrorDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.response.respond

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.09
 */

const val AUTH_JWT = "auth-jwt"

/**
 * Route di dalam `authenticate(AUTH_JWT) { }` wajib membawa `Authorization: Bearer <access token>`.
 * Tanda tangan, issuer, audience, dan exp diperiksa verifier; jti yang sudah logout ditolak.
 */
fun Application.configureSecurity(tokenService: TokenService) {
    install(Authentication) {
        jwt(AUTH_JWT) {
            realm = "katalog-kursus"
            verifier(tokenService.verifier)
            validate { credential ->
                if (tokenService.dicabut(credential.payload.id)) null else JWTPrincipal(credential.payload)
            }
            challenge { _, _ ->
                // Aplikasi Android menangkap 401 ini di TokenAuthenticator lalu melakukan refresh.
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorDto("TOKEN_TIDAK_VALID", "Token tidak ada atau kedaluwarsa"),
                )
            }
        }
    }
}
