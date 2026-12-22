package id.my.jvm.katalogkursus.api.data

import id.my.jvm.katalogkursus.api.model.ArtikelDto
import id.my.jvm.katalogkursus.api.model.PenulisDto
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.13
 */

/** 48 artikel (12 topik × 4 format judul), terbaru lebih dulu — cukup untuk 5 halaman berukuran 10. */
object DataArtikel {

    private val topik = listOf(
        "Kotlin Coroutines" to "Kotlin",
        "Kotlin Flow" to "Kotlin",
        "Null Safety Kotlin" to "Kotlin",
        "Jetpack Compose" to "Android",
        "Navigation Compose" to "Android",
        "Hilt" to "Android",
        "Retrofit" to "Networking",
        "OkHttp Interceptor" to "Networking",
        "Paging 3" to "Android",
        "Material 3" to "UI/UX",
        "REST API" to "Networking",
        "JWT" to "Keamanan",
    )

    private val format = listOf(
        "Mengenal %s dari Nol",
        "Tips %s untuk Proyek Nyata",
        "Kesalahan Umum saat Memakai %s",
        "%s: Studi Kasus Aplikasi Katalog Kursus",
    )

    private val penulis = listOf("Ani Rahmawati", "Budi Santoso", "Citra Lestari", "Dimas Pratama")

    val semua: List<ArtikelDto> = run {
        val terbaru = Instant.parse("2026-12-20T02:00:00Z")
        var id = 0
        format.flatMapIndexed { f, pola ->
            topik.mapIndexed { t, (nama, kategori) ->
                val i = id++
                ArtikelDto(
                    id = i + 1,
                    judul = pola.format(nama),
                    ringkasan = "Ringkasan artikel tentang ${nama.lowercase()} untuk developer Android.",
                    isi = isi(nama),
                    kategori = kategori,
                    penulis = PenulisDto(nama = penulis[(f + t) % penulis.size]),
                    tags = listOf(kategori.lowercase(), "android").distinct(),
                    publishedAt = terbaru.minus(i.toLong() * 19, ChronoUnit.HOURS).toString(),
                )
            }
        }
    }

    /** Pencarian sederhana di judul & ringkasan, tidak peka huruf besar/kecil. */
    fun cari(q: String): List<ArtikelDto> =
        if (q.isBlank()) semua
        else semua.filter { it.judul.contains(q, ignoreCase = true) || it.ringkasan.contains(q, ignoreCase = true) }

    private fun isi(topik: String) = """
        $topik adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

        Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

        Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.
    """.trimIndent()
}
