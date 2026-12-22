package id.my.jvm.katalogkursus.api.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install
import io.ktor.server.request.path
import kotlinx.coroutines.delay

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.15
 */

/**
 * Menunda setiap request API sebanyak [latensiMs] agar perilaku jaringan terasa (skeleton, tombol loading).
 * `GET /`, `/health`, dan Swagger UI (`/swagger/...`) tidak ditunda. `delay` tidak memblokir thread, jadi request lain tetap dilayani.
 */
fun Application.configureLatensi(latensiMs: Long) {
    if (latensiMs <= 0) return
    install(
        createApplicationPlugin("Latensi") {
            onCall { call ->
                val path = call.request.path()
                if (path != "/" && path != "/health" && !path.startsWith("/swagger")) delay(latensiMs)
            }
        },
    )
}
