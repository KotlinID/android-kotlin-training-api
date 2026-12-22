package id.my.jvm.katalogkursus.api

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.02
 */

/**
 * Konfigurasi server. Semua nilai bisa diubah lewat environment variable, mis.
 * `ACCESS_TTL_DETIK=30 ./gradlew run` agar refresh token lebih cepat terlihat.
 */
data class AppConfig(
    val port: Int = 8080,
    /** Kunci HMAC untuk menandatangani JWT. Ganti di luar latihan! */
    val jwtSecret: String = "rahasia-latihan-katalog-kursus-ganti-di-produksi",
    val jwtIssuer: String = "katalog-kursus-api",
    val jwtAudience: String = "katalog-kursus-android",
    /** Masa berlaku access token. Sengaja pendek (2 menit) agar refresh token otomatis bisa diamati. */
    val accessTtlDetik: Long = 120,
    /** Jeda buatan per request agar skeleton & indikator loading di aplikasi terlihat. 0 = tanpa jeda. */
    val latensiMs: Long = 600,
    /** Lama respons untuk simulasi `q=timeout`; harus lebih lama dari readTimeout OkHttp (20 detik). */
    val timeoutDetik: Long = 25,
    /** MySQL. Bawaan cocok dengan `docker compose up -d mysql` (lihat compose.yaml). */
    val dbUrl: String = "jdbc:mysql://localhost:3306/katalog_kursus",
    val dbUser: String = "katalog",
    val dbPassword: String = "katalog",
) {
    companion object {
        fun dariEnv(env: Map<String, String> = System.getenv()): AppConfig {
            val bawaan = AppConfig()
            return AppConfig(
                port = env["PORT"]?.toIntOrNull() ?: bawaan.port,
                jwtSecret = env["JWT_SECRET"]?.takeIf { it.isNotBlank() } ?: bawaan.jwtSecret,
                accessTtlDetik = env["ACCESS_TTL_DETIK"]?.toLongOrNull() ?: bawaan.accessTtlDetik,
                latensiMs = env["LATENSI_MS"]?.toLongOrNull() ?: bawaan.latensiMs,
                timeoutDetik = env["TIMEOUT_DETIK"]?.toLongOrNull() ?: bawaan.timeoutDetik,
                dbUrl = env["DB_URL"]?.takeIf { it.isNotBlank() } ?: bawaan.dbUrl,
                dbUser = env["DB_USER"]?.takeIf { it.isNotBlank() } ?: bawaan.dbUser,
                dbPassword = env["DB_PASSWORD"] ?: bawaan.dbPassword,
            )
        }
    }
}
