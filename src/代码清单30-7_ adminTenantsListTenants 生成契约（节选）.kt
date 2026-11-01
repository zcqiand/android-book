        /**
        * GET /api/v1/admin/tenants
        *
        * 分页：page 0 基（Spring Data Pageable），首页 page&#x3D;0；pageSize 每页条数。
         * @param page  (optional)
         * @param pageSize  (optional)
         * @return AdminTenantsListTenants200Response
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun adminTenantsListTenants(page: kotlin.Int? = null, pageSize: kotlin.Int? = null): HttpResponse<AdminTenantsListTenants200Response> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody =
                    io.ktor.client.utils.EmptyContent

            val localVariableQuery = mutableMapOf<String, List<String>>()
            page?.apply { localVariableQuery["page"] = listOf("$page") }
            pageSize?.apply { localVariableQuery["pageSize"] = listOf("$pageSize") }

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.GET,
            "/api/v1/admin/tenants",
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