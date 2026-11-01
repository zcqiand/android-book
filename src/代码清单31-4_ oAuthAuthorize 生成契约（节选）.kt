open suspend fun oAuthAuthorize(
    authorizeCodeRequest: AuthorizeCodeRequest
): HttpResponse<OAuthAuthorize200Response> {
  val localVariableAuthNames = listOf<String>()
  val localVariableBody = authorizeCodeRequest
  val localVariableQuery = mutableMapOf<String, List<String>>()
  val localVariableHeaders = mutableMapOf<String, String>()
  val localVariableConfig = RequestConfig<kotlin.Any?>(
      RequestMethod.POST,
      "/api/v1/oauth/authorize",
      query = localVariableQuery,
      headers = localVariableHeaders,
      requiresAuthentication = false,
  )
  return jsonRequest(localVariableConfig, localVariableBody, localVariableAuthNames).wrap()
}