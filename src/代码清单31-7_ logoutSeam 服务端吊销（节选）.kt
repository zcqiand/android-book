fun logoutSeam(
    store: SessionStore,
    tokens: TokenHolder,
): suspend () -> Unit {
  return {
    val baseUrl = store.baseUrl
    if (baseUrl != null) {
      try {
        AuthApi(
                baseUrl = ApiGlue.normalizeBaseURL(baseUrl),
                httpClientConfig = ApiGlue.bearerClientConfig(tokens),
            )
            .sessionsLogout()
      } catch (e: Exception) {
        // 吊销失败不阻断登出
      }
    }
  }
}