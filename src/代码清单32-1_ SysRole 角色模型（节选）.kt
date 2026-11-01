@Serializable
data class SysRole (

    @Contextual @SerialName(value = "id")
    val id: kotlin.uuid.Uuid,

    @Contextual @SerialName(value = "tenantId")
    val tenantId: kotlin.uuid.Uuid,

    @SerialName(value = "clientId")
    val clientId: kotlin.String,

    @SerialName(value = "roleCode")
    val roleCode: kotlin.String,

    @SerialName(value = "roleName")
    val roleName: kotlin.String,

    @SerialName(value = "isPreset")
    val isPreset: kotlin.Boolean,

    @SerialName(value = "status")
    val status: kotlin.Int,

    @SerialName(value = "createdAt")
    val createdAt: kotlin.String,

    @SerialName(value = "updatedAt")
    val updatedAt: kotlin.String,

    @SerialName(value = "description")
    val description: kotlin.String? = null

) {

}