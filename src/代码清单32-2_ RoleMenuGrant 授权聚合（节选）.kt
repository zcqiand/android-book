@Serializable
data class RoleMenuGrant (

    @Contextual @SerialName(value = "roleId")
    val roleId: kotlin.uuid.Uuid,

    @Contextual @SerialName(value = "tenantId")
    val tenantId: kotlin.uuid.Uuid,

    @SerialName(value = "menuIds")
    val menuIds: kotlin.collections.List<kotlin.String>,

    @SerialName(value = "updatedAt")
    val updatedAt: kotlin.String

) {

}