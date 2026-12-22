package id.my.jvm.katalogkursus.api.data

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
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

data class Pengguna(
    val id: Int,
    val nama: String,
    val email: String,
    val passwordHash: String,
)

class PenggunaRepository(private val db: Db) {
    /** Kolasi bawaan MySQL tidak peka huruf besar/kecil, jadi "Peserta@Contoh.id" tetap cocok. */
    suspend fun cariEmail(email: String): Pengguna? = db.query {
        PenggunaTable.selectAll().where { PenggunaTable.email eq email.trim() }.singleOrNull()?.keDomain()
    }

    suspend fun cariId(id: Int): Pengguna? = db.query {
        PenggunaTable.selectAll().where { PenggunaTable.id eq id }.singleOrNull()?.keDomain()
    }

    private fun ResultRow.keDomain() = Pengguna(
        id = this[PenggunaTable.id],
        nama = this[PenggunaTable.nama],
        email = this[PenggunaTable.email],
        passwordHash = this[PenggunaTable.passwordHash],
    )
}
