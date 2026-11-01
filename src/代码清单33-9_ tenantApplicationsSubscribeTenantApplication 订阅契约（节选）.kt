        /**
        * POST /api/v1/tenants/{tenantId}/applications
        *
        *
         * @param tenantId
         * @param subscribeTenantApplicationRequest
         * @return TenantApplication
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun tenantApplicationsSubscribeTenantApplication(tenantId: kotlin.String, subscribeTenantApplicationRequest: SubscribeTenantApplicationRequest): HttpResponse<TenantApplication> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody = subscribeTenantApplicationRequest

            val localVariableQuery = mutableMapOf<String, List<String>>()

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.POST,
            "/api/v1/tenants/{tenantId}/applications".replace("{" + "tenantId" + "}", "$tenantId"),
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