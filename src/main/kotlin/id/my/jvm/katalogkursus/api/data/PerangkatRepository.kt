package id.my.jvm.katalogkursus.api.data

import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import java.time.Clock

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 04.56
 */

data class Perangkat(val token: String, val platform: String, val model: String)

class PerangkatRepository(private val db: Db, private val jam: Clock) {
    /** Upsert: token yang sama (mis. HP dipakai login akun lain) pindah ke pengguna yang sekarang login. */
    suspend fun daftar(penggunaId: Int, token: String, platform: String, model: String) = db.query {
        PerangkatTable.upsert {
            it[PerangkatTable.token] = token
            it[PerangkatTable.penggunaId] = penggunaId
            it[PerangkatTable.platform] = platform
            it[PerangkatTable.model] = model
            it[PerangkatTable.diperbaruiPada] = jam.instant().keDb()
        }
        Unit
    }

    /** Hanya menghapus token milik pengguna itu sendiri; token yang tidak ada diabaikan (idempoten). */
    suspend fun hapus(penggunaId: Int, token: String) = db.query {
        PerangkatTable.deleteWhere { (PerangkatTable.token eq token) and (PerangkatTable.penggunaId eq penggunaId) }
        Unit
    }

    /** Dipakai pengirim push (belum ada di latihan ini) dan test. */
    suspend fun milik(penggunaId: Int): List<Perangkat> = db.query {
        PerangkatTable.selectAll().where { PerangkatTable.penggunaId eq penggunaId }.map {
            Perangkat(it[PerangkatTable.token], it[PerangkatTable.platform], it[PerangkatTable.model])
        }
    }
}
