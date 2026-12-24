package id.my.jvm.katalogkursus.api.data

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.api.ExposedBlob
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import java.time.Clock
import java.time.Instant

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 04.52
 */

data class FotoProfil(val konten: ByteArray, val tipe: String, val diperbaruiPada: Instant)

class FotoProfilRepository(private val db: Db, private val jam: Clock) {
    /** Satu foto per pengguna: upload berikutnya menimpa yang lama. Mengembalikan waktu simpan. */
    suspend fun simpan(penggunaId: Int, konten: ByteArray, tipe: String): Instant {
        val sekarang = jam.instant()
        db.query {
            FotoProfilTable.upsert {
                it[FotoProfilTable.penggunaId] = penggunaId
                it[FotoProfilTable.konten] = ExposedBlob(konten)
                it[FotoProfilTable.tipe] = tipe
                it[FotoProfilTable.diperbaruiPada] = sekarang.keDb()
            }
        }
        return sekarang
    }

    suspend fun ambil(penggunaId: Int): FotoProfil? = db.query {
        FotoProfilTable.selectAll().where { FotoProfilTable.penggunaId eq penggunaId }.singleOrNull()?.let {
            FotoProfil(
                konten = it[FotoProfilTable.konten].bytes,
                tipe = it[FotoProfilTable.tipe],
                diperbaruiPada = it[FotoProfilTable.diperbaruiPada].keInstant(),
            )
        }
    }

    /** Untuk `GET /profil`: cukup waktu perubahan terakhir, tanpa memuat isi foto. */
    suspend fun versi(penggunaId: Int): Instant? = db.query {
        FotoProfilTable.select(FotoProfilTable.diperbaruiPada)
            .where { FotoProfilTable.penggunaId eq penggunaId }
            .singleOrNull()
            ?.get(FotoProfilTable.diperbaruiPada)
            ?.keInstant()
    }
}
