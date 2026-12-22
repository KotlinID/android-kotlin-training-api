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
 * Time: 04.06
 */

/** Field diberi nilai bawaan agar field yang hilang menjadi error validasi 422, bukan 400. */
@Serializable
data class LoginRequest(val email: String = "", val password: String = "")

@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String = "")

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    /** Masa berlaku access token dalam detik. */
    @SerialName("expires_in") val expiresIn: Long,
)

@Serializable
data class ProfilDto(
    val id: Int,
    val nama: String,
    val email: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)
