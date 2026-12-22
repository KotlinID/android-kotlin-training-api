package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.auth.TokenService
import id.my.jvm.katalogkursus.api.plugins.configureLatensi
import id.my.jvm.katalogkursus.api.plugins.configureMonitoring
import id.my.jvm.katalogkursus.api.plugins.configureSecurity
import id.my.jvm.katalogkursus.api.plugins.configureSerialization
import id.my.jvm.katalogkursus.api.plugins.configureStatusPages
import id.my.jvm.katalogkursus.api.routes.artikelRoutes
import id.my.jvm.katalogkursus.api.routes.authRoutes
import id.my.jvm.katalogkursus.api.routes.infoRoutes
import id.my.jvm.katalogkursus.api.routes.kursusRoutes
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.routing.routing

/**
 * Backend latihan Sesi 3. Jalankan dengan `./gradlew run`, lalu dari emulator akses `http://10.0.2.2:8080/`.
 * Host 0.0.0.0 agar juga bisa diakses HP fisik di jaringan yang sama.
 */
fun main() {
    val config = AppConfig.dariEnv()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

/** Dipisah dari [main] agar test bisa memasang aplikasi yang sama dengan konfigurasi berbeda. */
fun Application.module(
    config: AppConfig = AppConfig(),
    tokenService: TokenService = TokenService(config),
) {
    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureSecurity(tokenService)
    configureLatensi(config.latensiMs)
    routing {
        infoRoutes(config)
        authRoutes(tokenService)
        artikelRoutes(config)
        kursusRoutes()
    }
}
