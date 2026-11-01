        /**
        * PUT /api/v1/tenants/{tenantId}/roles/{roleId}/menus
        *
        *
         * @param tenantId
         * @param roleId
         * @param setSysRoleMenusRequest
         * @param clientId  (optional)
         * @return RoleMenuGrant
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun tenantRoleMenusSetSysRoleMenus(tenantId: kotlin.String, roleId: kotlin.String, setSysRoleMenusRequest: SetSysRoleMenusRequest, clientId: kotlin.String? = null): HttpResponse<RoleMenuGrant> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody = setSysRoleMenusRequest

            val localVariableQuery = mutableMapOf<String, List<String>>()
            clientId?.apply { localVariableQuery["clientId"] = listOf("$clientId") }

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.PUT,
            "/api/v1/tenants/{tenantId}/roles/{roleId}/menus".replace("{" + "tenantId" + "}", "$tenantId").replace("{" + "roleId" + "}", "$roleId"),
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