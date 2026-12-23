package id.my.jvm.katalogkursus.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.12
 */

/** Envelope respons: `{"success":true,"data":...,"meta":{...}}`. */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val data: T? = null,
    val meta: Meta? = null,
    val message: String? = null,
)

@Serializable
data class Meta(
    val page: Int,
    @SerialName("total_pages") val totalPages: Int,
    val total: Int,
)

@Serializable
data class ArtikelDto(
    val id: Int,
    val judul: String,
    val ringkasan: String,
    val isi: String,
    val kategori: String,
    val penulis: PenulisDto,
    val tags: List<String>,
    @SerialName("cover_url") val coverUrl: String? = null,
    /** ISO-8601 UTC, mis. "2026-12-14T09:30:00Z". */
    @SerialName("published_at") val publishedAt: String,
)

@Serializable
data class PenulisDto(
    val nama: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)

@Serializable
data class KursusDto(
    val id: Int,
    val judul: String,
    val kategori: String,
    @SerialName("jumlah_materi") val jumlahMateri: Int,
    val level: String,
    /** Rupiah tanpa desimal; 0 = gratis. */
    val harga: Long,
    @SerialName("harga_normal") val hargaNormal: Long,
    val peserta: Int,
    val deskripsi: String,
)

@Serializable
data class PendaftaranRequest(
    val nama: String = "",
    val email: String = "",
    val level: String = "",
)

/** Satu baris peserta di `GET /kursus/{id}/pendaftaran` (hanya untuk pengguna yang login). */
@Serializable
data class PesertaDto(
    val id: Long,
    val nama: String,
    val email: String,
    val level: String,
    /** ISO-8601 UTC, mis. "2026-12-23T08:15:00Z". */
    @SerialName("terdaftar_pada") val terdaftarPada: String,
)
