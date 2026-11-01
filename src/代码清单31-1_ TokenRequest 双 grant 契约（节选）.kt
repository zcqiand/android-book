@Serializable
data class TokenRequest (
    @SerialName(value = "grantType")
    val grantType: TokenRequest.GrantType,

    @SerialName(value = "clientId")
    val clientId: kotlin.String,

    @SerialName(value = "code")
    val code: kotlin.String? = null,

    @SerialName(value = "refreshToken")
    val refreshToken: kotlin.String? = null,
) {
    @Serializable
    enum class GrantType(val value: kotlin.String) {
        @SerialName(value = "authorization_code") authorization_code("authorization_code"),
        @SerialName(value = "refresh_token") refresh_token("refresh_token");
    }
}