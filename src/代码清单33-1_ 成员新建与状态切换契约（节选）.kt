        /**
        * POST /api/v1/tenants/{tenantId}/members
        *
        *
         * @param tenantId
         * @param createSysUserRequest
         * @return TenantMemberUserView
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun tenantMembersCreateTenantUser(tenantId: kotlin.String, createSysUserRequest: CreateSysUserRequest): HttpResponse<TenantMemberUserView> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody = createSysUserRequest

            val localVariableQuery = mutableMapOf<String, List<String>>()

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.POST,
            "/api/v1/tenants/{tenantId}/members".replace("{" + "tenantId" + "}", "$tenantId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            )

            return jsonRequest(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
            ).wrap()
            }

        /**
        * PATCH /api/v1/tenants/{tenantId}/members/{userId}/status
        *
        *
         * @param tenantId
         * @param userId
         * @param tenantMembersChangeTenantUserStatusRequest
         * @return TenantMemberUserView
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun tenantMembersChangeTenantUserStatus(tenantId: kotlin.String, userId: kotlin.String, tenantMembersChangeTenantUserStatusRequest: TenantMembersChangeTenantUserStatusRequest): HttpResponse<TenantMemberUserView> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody = tenantMembersChangeTenantUserStatusRequest

            val localVariableQuery = mutableMapOf<String, List<String>>()

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.PATCH,
            "/api/v1/tenants/{tenantId}/members/{userId}/status".replace("{" + "tenantId" + "}", "$tenantId").replace("{" + "userId" + "}", "$userId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            )

            return jsonRequest(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
            ).wrap()
            }