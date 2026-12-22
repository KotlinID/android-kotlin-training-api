package id.my.jvm.katalogkursus.api.data

import id.my.jvm.katalogkursus.api.model.KursusDto
import java.util.concurrent.ConcurrentHashMap

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.14
 */

/** Katalog kursus yang sama dengan data dummy Sesi 2 (FakeKursusRepository). */
object DataKursus {
    val semua: List<KursusDto> = listOf(
        KursusDto(1, "Dasar Pemrograman Kotlin", "Kotlin", 24, "Pemula", 0, 0, 1250,
            "Mulai dari variabel, fungsi, null safety, hingga collection. Cocok untuk developer Java yang ingin beralih ke Kotlin dengan cepat dan idiomatis."),
        KursusDto(2, "Kotlin Coroutines & Flow", "Kotlin", 18, "Menengah", 249_000, 399_000, 640,
            "Pelajari suspend function, structured concurrency, Flow, StateFlow, dan penanganan error pada kode asinkron modern."),
        KursusDto(3, "Jetpack Compose untuk Pemula", "Android", 30, "Pemula", 199_000, 299_000, 980,
            "Bangun UI deklaratif dengan composable, modifier, layout, state, dan Material 3 langkah demi langkah."),
        KursusDto(4, "Arsitektur Aplikasi Android", "Android", 22, "Menengah", 349_000, 349_000, 410,
            "MVVM, Clean Architecture, Repository, Use Case, dan Dependency Injection dengan Hilt untuk aplikasi yang mudah dirawat."),
        KursusDto(5, "Room & DataStore", "Android", 14, "Menengah", 179_000, 249_000, 305,
            "Simpan data lokal dengan Room, migrasi skema, relasi tabel, serta preferensi dengan DataStore."),
        KursusDto(6, "Testing Aplikasi Android", "Android", 16, "Mahir", 299_000, 449_000, 190,
            "Unit test ViewModel, fake repository, UI test Compose, dan integrasi CI untuk menjaga kualitas aplikasi."),
        KursusDto(7, "Prinsip Desain UI Mobile", "UI/UX", 12, "Pemula", 0, 0, 870,
            "Hierarki visual, tipografi, warna, spacing, dan aksesibilitas untuk antarmuka mobile yang nyaman dipakai."),
        KursusDto(8, "Figma untuk Developer", "UI/UX", 10, "Pemula", 99_000, 149_000, 520,
            "Membaca desain, inspect ukuran & warna, serta menerjemahkan komponen Figma ke Compose."),
        KursusDto(9, "REST API dengan Ktor", "Backend", 20, "Menengah", 279_000, 279_000, 260,
            "Membuat REST API dengan Ktor: routing, serialization, autentikasi JWT, dan koneksi database."),
        KursusDto(10, "Spring Boot dengan Kotlin", "Backend", 26, "Mahir", 399_000, 599_000, 345,
            "Bangun backend production-ready dengan Spring Boot, Spring Data JPA, validasi, dan testing memakai Kotlin."),
    )

    val LEVEL = setOf("Pemula", "Menengah", "Mahir")

    /** "kursusId|email" yang sudah terdaftar. Hilang saat server dimatikan. */
    private val pendaftaran = ConcurrentHashMap.newKeySet<String>()

    fun cari(id: Int): KursusDto? = semua.firstOrNull { it.id == id }

    /** @return false bila email sudah terdaftar di kursus tersebut. */
    fun daftar(kursusId: Int, email: String): Boolean = pendaftaran.add("$kursusId|${email.trim().lowercase()}")
}
