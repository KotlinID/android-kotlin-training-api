package id.my.jvm.katalogkursus.api.model

import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 04.03
 */

/**
 * Format error yang dibaca aplikasi Android (ErrorDto), mis. HTTP 422:
 * `{"code":"VALIDASI","message":"Validasi gagal","fields":{"email":"Email belum terdaftar"}}`
 */
@Serializable
data class ErrorDto(
    val code: String,
    val message: String,
    val fields: Map<String, String> = emptyMap(),
)

/** Dilempar dari route; StatusPages mengubahnya menjadi respons [ErrorDto] dengan status yang sesuai. */
class ApiException(
    val status: Int,
    val code: String,
    override val message: String,
    val fields: Map<String, String> = emptyMap(),
) : RuntimeException(message)
