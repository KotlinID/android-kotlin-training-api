package id.my.jvm.katalogkursus.api.data

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.datetime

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

/*
 * Pemetaan tabel untuk Exposed. Skema sebenarnya dibuat oleh Flyway (db/migration/V1_23122026_0509__buat_tabel.sql),
 * jadi definisi di sini harus mengikuti file SQL tersebut.
 */

object PenggunaTable : Table("pengguna") {
    val id = integer("id").autoIncrement()
    val nama = varchar("nama", 100)
    val email = varchar("email", 190)
    val passwordHash = varchar("password_hash", 255)
    override val primaryKey = PrimaryKey(id)
}

object ArtikelTable : Table("artikel") {
    val id = integer("id").autoIncrement()
    val judul = varchar("judul", 200)
    val ringkasan = varchar("ringkasan", 500)
    val isi = text("isi")
    val kategori = varchar("kategori", 50)
    val penulis = varchar("penulis", 100)
    val tags = varchar("tags", 200)
    val coverUrl = varchar("cover_url", 500).nullable()
    val publishedAt = datetime("published_at")
    override val primaryKey = PrimaryKey(id)
}

object KursusTable : Table("kursus") {
    val id = integer("id").autoIncrement()
    val judul = varchar("judul", 200)
    val kategori = varchar("kategori", 50)
    val jumlahMateri = integer("jumlah_materi")
    val level = varchar("level", 20)
    val harga = long("harga")
    val hargaNormal = long("harga_normal")
    val peserta = integer("peserta")
    val deskripsi = text("deskripsi")
    override val primaryKey = PrimaryKey(id)
}

object PendaftaranTable : Table("pendaftaran") {
    val id = long("id").autoIncrement()
    val kursusId = integer("kursus_id")
    val nama = varchar("nama", 100)
    val email = varchar("email", 190)
    val level = varchar("level", 20)
    val dibuatPada = datetime("dibuat_pada")
    override val primaryKey = PrimaryKey(id)
}

object RefreshTokenTable : Table("refresh_token") {
    val tokenHash = varchar("token_hash", 64)
    val penggunaId = integer("pengguna_id")
    val sid = varchar("sid", 36)
    val kedaluwarsa = datetime("kedaluwarsa")
    override val primaryKey = PrimaryKey(tokenHash)
}

object TokenDicabutTable : Table("token_dicabut") {
    val jti = varchar("jti", 36)
    val kedaluwarsa = datetime("kedaluwarsa")
    override val primaryKey = PrimaryKey(jti)
}

object FotoProfilTable : Table("foto_profil") {
    val penggunaId = integer("pengguna_id")
    val konten = blob("konten")
    val tipe = varchar("tipe", 50)
    val diperbaruiPada = datetime("diperbarui_pada")
    override val primaryKey = PrimaryKey(penggunaId)
}

object PerangkatTable : Table("perangkat") {
    val token = varchar("token", 255)
    val penggunaId = integer("pengguna_id")
    val platform = varchar("platform", 20)
    val model = varchar("model", 100)
    val diperbaruiPada = datetime("diperbarui_pada")
    override val primaryKey = PrimaryKey(token)
}
