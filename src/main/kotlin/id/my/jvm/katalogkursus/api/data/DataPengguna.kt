package id.my.jvm.katalogkursus.api.data

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.07
 */

data class Pengguna(
    val id: Int,
    val nama: String,
    val email: String,
    /** Disimpan polos HANYA karena ini server latihan. Di produksi simpan hash (bcrypt/argon2). */
    val password: String,
)

/** Akun latihan yang sama dengan server tiruan di aplikasi Android. */
object DataPengguna {
    val semua: List<Pengguna> = listOf(
        Pengguna(id = 1, nama = "Peserta Training", email = "peserta@contoh.id", password = "rahasia123"),
    )

    fun cariEmail(email: String): Pengguna? = semua.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }

    fun cariId(id: Int): Pengguna? = semua.firstOrNull { it.id == id }
}
