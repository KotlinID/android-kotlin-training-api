package id.my.jvm.katalogkursus.api.data

import id.my.jvm.katalogkursus.api.model.KursusDto
import id.my.jvm.katalogkursus.api.model.PendaftaranRequest
import id.my.jvm.katalogkursus.api.model.PesertaDto
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectAll
import java.time.Clock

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

data class HalamanPeserta(val data: List<PesertaDto>, val total: Int)

class KursusRepository(private val db: Db, private val jam: Clock = Clock.systemUTC()) {
    suspend fun semua(): List<KursusDto> = db.query {
        KursusTable.selectAll().orderBy(KursusTable.id to SortOrder.ASC).map { it.keDto() }
    }

    suspend fun ada(id: Int): Boolean = db.query {
        !KursusTable.selectAll().where { KursusTable.id eq id }.empty()
    }

    /**
     * Menyimpan pendaftaran. UNIQUE (kursus_id, email) di database yang menjaga satu email sekali per kursus,
     * jadi tetap benar walau dua request datang bersamaan.
     * @return false bila email sudah terdaftar di kursus tersebut.
     */
    suspend fun daftar(kursusId: Int, req: PendaftaranRequest): Boolean = db.query {
        PendaftaranTable.insertIgnore {
            it[PendaftaranTable.kursusId] = kursusId
            it[nama] = req.nama.trim()
            it[email] = req.email.trim().lowercase()
            it[level] = req.level
            it[dibuatPada] = jam.instant().keDb()
        }.insertedCount > 0
    }

    /**
     * Peserta satu kursus, terbaru lebih dulu. Setara:
     * `SELECT ... FROM pendaftaran WHERE kursus_id = ? ORDER BY dibuat_pada DESC, id DESC LIMIT ? OFFSET ?`
     * (memakai indeks UNIQUE (kursus_id, email)).
     */
    suspend fun peserta(kursusId: Int, page: Int, size: Int): HalamanPeserta = db.query {
        fun dasar() = PendaftaranTable.selectAll().where { PendaftaranTable.kursusId eq kursusId }
        val total = dasar().count().toInt()
        val data = dasar()
            .orderBy(PendaftaranTable.dibuatPada to SortOrder.DESC, PendaftaranTable.id to SortOrder.DESC)
            .limit(size)
            .offset((page - 1).toLong() * size)
            .map {
                PesertaDto(
                    id = it[PendaftaranTable.id],
                    nama = it[PendaftaranTable.nama],
                    email = it[PendaftaranTable.email],
                    level = it[PendaftaranTable.level],
                    terdaftarPada = it[PendaftaranTable.dibuatPada].keInstant().toString(),
                )
            }
        HalamanPeserta(data, total)
    }

    private fun ResultRow.keDto() = KursusDto(
        id = this[KursusTable.id],
        judul = this[KursusTable.judul],
        kategori = this[KursusTable.kategori],
        jumlahMateri = this[KursusTable.jumlahMateri],
        level = this[KursusTable.level],
        harga = this[KursusTable.harga],
        hargaNormal = this[KursusTable.hargaNormal],
        peserta = this[KursusTable.peserta],
        deskripsi = this[KursusTable.deskripsi],
    )

    companion object {
        val LEVEL = setOf("Pemula", "Menengah", "Mahir")
    }
}
