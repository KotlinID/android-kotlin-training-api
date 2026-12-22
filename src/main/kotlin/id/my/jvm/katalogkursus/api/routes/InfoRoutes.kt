package id.my.jvm.katalogkursus.api.routes

import id.my.jvm.katalogkursus.api.AppConfig
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.07
 */

@Serializable
data class InfoApi(
    val nama: String,
    val versi: String,
    val dokumentasi: String,
    val endpoint: List<String>,
)

@Serializable
data class Health(val status: String)

/** `GET /` membantu peserta memastikan emulator sudah bisa menjangkau server. */
fun Route.infoRoutes(config: AppConfig) {
    get("/") {
        call.respond(
            InfoApi(
                nama = "Katalog Kursus API (latihan Sesi 3)",
                versi = "1.0.0",
                dokumentasi = "https://github.com/KotlinID/android-kotlin-training-api",
                endpoint = ENDPOINT,
            ),
        )
    }
    get("/health") {
        call.respond(Health(status = "UP"))
    }
}

internal val ENDPOINT = listOf(
    "POST /auth/login",
    "POST /auth/refresh",
    "POST /auth/logout",
    "GET  /profil",
    "GET  /artikel?page=&size=&q=",
    "GET  /artikel/{id}",
    "GET  /kursus",
    "POST /kursus/{id}/pendaftaran",
)
