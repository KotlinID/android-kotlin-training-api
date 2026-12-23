package id.my.jvm.katalogkursus.api.data

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import id.my.jvm.katalogkursus.api.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 05.09
 */

/**
 * Koneksi MySQL: pool HikariCP, migrasi Flyway (`resources/db/migration`), lalu Exposed di atasnya.
 *
 * Query JDBC bersifat blocking, jadi [query] menjalankannya di Dispatchers.IO agar thread Netty
 * tetap bebas melayani request lain.
 */
class Db private constructor(private val dataSource: HikariDataSource) {
    val database: Database = Database.connect(dataSource)

    suspend fun <T> query(blok: suspend JdbcTransaction.() -> T): T =
        withContext(Dispatchers.IO) { suspendTransaction(database) { blok() } }

    /** Untuk `/health`: true bila database bisa menjawab `SELECT 1`. */
    suspend fun sehat(): Boolean =
        runCatching { query { exec("SELECT 1") { it.next() } } }.getOrNull() == true

    fun tutup() = dataSource.close()

    companion object {
        fun hubungkan(config: AppConfig): Db {
            val hikari = HikariConfig().apply {
                jdbcUrl = config.dbUrl
                username = config.dbUser
                password = config.dbPassword
                maximumPoolSize = 5
                poolName = "katalog-kursus"
                // Di docker compose MySQL butuh beberapa detik untuk siap: tunggu sampai 60 detik saat start.
                initializationFailTimeout = 60_000
                addDataSourceProperty("characterEncoding", "UTF-8")
                addDataSourceProperty("connectionTimeZone", "UTC")
                // Tanpa ini Connector/J menggeser DATETIME sebesar zona waktu JVM saat menulis (mis. WIB −7 jam),
                // sedangkan saat membaca tidak: nilai UTC dari keDb() harus tersimpan apa adanya.
                addDataSourceProperty("preserveInstants", "false")
            }
            val dataSource = HikariDataSource(hikari)
            Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate()
            return Db(dataSource)
        }
    }
}

/** Kolom waktu disimpan sebagai DATETIME UTC; konversi eksplisit agar tidak bergantung zona waktu JVM. */
fun Instant.keDb(): LocalDateTime = LocalDateTime.ofInstant(this, ZoneOffset.UTC)

fun LocalDateTime.keInstant(): Instant = toInstant(ZoneOffset.UTC)
