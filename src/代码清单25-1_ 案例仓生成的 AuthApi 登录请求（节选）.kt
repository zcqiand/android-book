        /**
        * POST /api/auth/native-login
        * 
        * 
         * @param loginRequest  
         * @return LoginResponse
        */
            @Suppress("UNCHECKED_CAST")
        open suspend fun authNativeLogin(loginRequest: LoginRequest): HttpResponse<LoginResponse> {

            val localVariableAuthNames = listOf<String>()

            val localVariableBody = loginRequest

            val localVariableQuery = mutableMapOf<String, List<String>>()

            val localVariableHeaders = mutableMapOf<String, String>()

            val localVariableConfig = RequestConfig<kotlin.Any?>(
            RequestMethod.POST,
            "/api/auth/native-login",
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