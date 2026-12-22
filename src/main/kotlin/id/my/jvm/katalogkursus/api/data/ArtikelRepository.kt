package id.my.jvm.katalogkursus.api.data

import id.my.jvm.katalogkursus.api.model.ArtikelDto
import id.my.jvm.katalogkursus.api.model.PenulisDto
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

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

data class HalamanArtikel(val data: List<ArtikelDto>, val total: Int)

class ArtikelRepository(private val db: Db) {
    /**
     * Pencarian di judul & ringkasan (LIKE, tidak peka huruf besar/kecil), terbaru lebih dulu. Setara:
     * `SELECT ... WHERE judul LIKE ? OR ringkasan LIKE ? ORDER BY published_at DESC, id LIMIT ? OFFSET ?`
     */
    suspend fun cari(q: String, page: Int, size: Int): HalamanArtikel = db.query {
        fun dasar(): Query = ArtikelTable.selectAll().apply {
            if (q.isNotBlank()) {
                val pola = "%${escapeLike(q)}%"
                where { (ArtikelTable.judul like pola) or (ArtikelTable.ringkasan like pola) }
            }
        }
        val total = dasar().count().toInt()
        val data = dasar()
            .orderBy(ArtikelTable.publishedAt to SortOrder.DESC, ArtikelTable.id to SortOrder.ASC)
            .limit(size)
            .offset((page - 1).toLong() * size)
            .map { it.keDto() }
        HalamanArtikel(data, total)
    }

    suspend fun cariId(id: Int): ArtikelDto? = db.query {
        ArtikelTable.selectAll().where { ArtikelTable.id eq id }.singleOrNull()?.keDto()
    }

    private fun ResultRow.keDto() = ArtikelDto(
        id = this[ArtikelTable.id],
        judul = this[ArtikelTable.judul],
        ringkasan = this[ArtikelTable.ringkasan],
        isi = this[ArtikelTable.isi],
        kategori = this[ArtikelTable.kategori],
        penulis = PenulisDto(nama = this[ArtikelTable.penulis]),
        tags = this[ArtikelTable.tags].split(',').map { it.trim() }.filter { it.isNotEmpty() },
        coverUrl = this[ArtikelTable.coverUrl],
        publishedAt = this[ArtikelTable.publishedAt].keInstant().toString(),
    )
}

/** `%` dan `_` dari pengguna diperlakukan sebagai huruf biasa, bukan wildcard LIKE. */
internal fun escapeLike(teks: String): String =
    teks.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
