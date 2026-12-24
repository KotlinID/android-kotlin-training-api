package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.auth.TokenService
import id.my.jvm.katalogkursus.api.data.ArtikelRepository
import id.my.jvm.katalogkursus.api.data.Db
import id.my.jvm.katalogkursus.api.data.FotoProfilRepository
import id.my.jvm.katalogkursus.api.data.KursusRepository
import id.my.jvm.katalogkursus.api.data.PenggunaRepository
import id.my.jvm.katalogkursus.api.data.PerangkatRepository
import id.my.jvm.katalogkursus.api.plugins.configureLatensi
import id.my.jvm.katalogkursus.api.plugins.configureMonitoring
import id.my.jvm.katalogkursus.api.plugins.configureSecurity
import id.my.jvm.katalogkursus.api.plugins.configureSerialization
import id.my.jvm.katalogkursus.api.plugins.configureStatusPages
import id.my.jvm.katalogkursus.api.routes.artikelRoutes
import id.my.jvm.katalogkursus.api.routes.authRoutes
import id.my.jvm.katalogkursus.api.routes.infoRoutes
import id.my.jvm.katalogkursus.api.routes.kursusRoutes
import id.my.jvm.katalogkursus.api.routes.perangkatRoutes
import id.my.jvm.katalogkursus.api.routes.profilRoutes
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.routing.routing
import java.time.Clock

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

/**
 * Dipisah dari [main] agar test bisa memasang aplikasi yang sama dengan konfigurasi berbeda.
 * @param db koneksi yang sudah ada (test berbagi satu container MySQL); null = buka koneksi dari [config]
 *   dan tutup saat aplikasi berhenti.
 */
fun Application.module(
    config: AppConfig = AppConfig(),
    db: Db? = null,
    jam: Clock = Clock.systemUTC(),
) {
    val database = db ?: Db.hubungkan(config).also { baru -> monitor.subscribe(ApplicationStopped) { baru.tutup() } }
    val tokenService = TokenService(config, database, jam)
    val penggunaRepository = PenggunaRepository(database)

    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureSecurity(tokenService)
    configureLatensi(config.latensiMs)
    routing {
        infoRoutes(database)
        authRoutes(tokenService, penggunaRepository)
        profilRoutes(penggunaRepository, FotoProfilRepository(database, jam))
        perangkatRoutes(PerangkatRepository(database, jam))
        artikelRoutes(config, ArtikelRepository(database))
        kursusRoutes(KursusRepository(database, jam))
    }
}
