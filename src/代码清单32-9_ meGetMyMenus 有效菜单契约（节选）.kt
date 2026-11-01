        /**
        * GET /api/v1/me/menus
        *
        *
         * @param clientId  (optional)
         * @return kotlin.collections.Map<kotlin.String, kotlin.collections.List<EffectiveMenuNode>>
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun meGetMyMenus(clientId: kotlin.String? = null): HttpResponse<kotlin.collections.Map<kotlin.String, kotlin.collections.List<EffectiveMenuNode>>> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody =
                    io.ktor.client.utils.EmptyContent

            val localVariableQuery = mutableMapOf<String, List<String>>()
            clientId?.apply { localVariableQuery["clientId"] = listOf("$clientId") }

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.GET,
            "/api/v1/me/menus",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            )

            return request(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
            ).wrap()
            }