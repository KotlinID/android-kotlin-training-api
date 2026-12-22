package id.my.jvm.katalogkursus.api.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.calllogging.processingTimeMillis
import io.ktor.server.request.httpMethod
import io.ktor.server.request.uri
import org.slf4j.event.Level

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.05
 */

/**
 * Satu baris log per request, mis. `200 OK: GET /artikel?page=1&size=10 (612 ms)`.
 * Header Authorization dan body sengaja tidak dicatat (berisi token & password).
 */
fun Application.configureMonitoring() {
    install(CallLogging) {
        level = Level.INFO
        format { call ->
            val status = call.response.status()
            val durasi = call.processingTimeMillis()
            "$status: ${call.request.httpMethod.value} ${call.request.uri} ($durasi ms)"
        }
    }
}
