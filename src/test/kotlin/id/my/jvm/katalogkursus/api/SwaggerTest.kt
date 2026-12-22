package id.my.jvm.katalogkursus.api

import id.my.jvm.katalogkursus.api.routes.ENDPOINT
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 05.48
 */

class SwaggerTest {

    private val spesifikasi = checkNotNull(javaClass.classLoader.getResource("openapi/documentation.yaml")).readText()

    @Test
    fun `swagger ui dan spesifikasi openapi bisa dibuka`() = ujiApi { client ->
        val halaman = client.get("/swagger")
        assertEquals(HttpStatusCode.OK, halaman.status)
        assertTrue("swagger-ui" in halaman.bodyAsText())

        val yaml = client.get("/swagger/documentation.yaml")
        assertEquals(HttpStatusCode.OK, yaml.status)
        assertTrue(yaml.bodyAsText().startsWith("openapi: 3"))
    }

    @Test
    fun `setiap endpoint di GET slash terdokumentasi di openapi`() {
        val belum = ENDPOINT
            .filterNot { it.contains("swagger") }
            .map { it.substringAfter(' ').trim().substringBefore('?') }
            .filterNot { path -> Regex("(?m)^  ${Regex.escape(path)}:$").containsMatchIn(spesifikasi) }
        assertTrue(belum.isEmpty(), "Belum ada di documentation.yaml: $belum")
    }
}
