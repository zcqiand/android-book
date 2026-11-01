@Serializable

data class TenantApplication (

    @Contextual @SerialName(value = "id")
    val id: kotlin.uuid.Uuid,

    @Contextual @SerialName(value = "tenantId")
    val tenantId: kotlin.uuid.Uuid,

    @SerialName(value = "clientId")
    val clientId: kotlin.String,

    @SerialName(value = "status")
    val status: kotlin.Int,

    @SerialName(value = "createdAt")
    val createdAt: kotlin.String,

    @SerialName(value = "expireTime")
    val expireTime: kotlin.String? = null

) {

}