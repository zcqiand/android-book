/**
 * 切租户 seam（swift switchTenant 同位）：meSwitchTenant 换发新 token 对——成功先把 token 入 TokenHolder 再返回
 * Success（VM 据此收编身份位）；失败 store 未被触碰，可重试。
 */
fun switchTenantSeam(
    store: SessionStore,
    tokens: TokenHolder,
): suspend (String) -> SwitchOutcome {
  return { tenantId ->
    val baseUrl = store.baseUrl
    if (baseUrl == null) {
      SwitchOutcome.Failure(AuthError.ClientNotConfigured())
    } else {
      try {
        val meApi =
            MeApi(
                baseUrl = ApiGlue.normalizeBaseURL(baseUrl),
                httpClientConfig = ApiGlue.bearerClientConfig(tokens),
            )
        val resp = meApi.meSwitchTenant(tenantId)
        if (!resp.success) {
          val bodyText = runCatching { resp.response.bodyAsText() }.getOrNull()
          SwitchOutcome.Failure(ApiGlue.mapHttpError(resp.status, bodyText))
        } else {
          val body = resp.body()
          tokens.accessToken = body.accessToken
          tokens.refreshToken = body.refreshToken
          // expiresAt 展示位（REQ-2026-002 Q2）：wire 层 String 化后 parse fail-closed 为 null
          SwitchOutcome.Success(
              tenantId = body.tenantId.toString(),
              expiresAt =
                  body.expiresAt?.let { runCatching { OffsetDateTime.parse(it) }.getOrNull() },
          )
        }
      } catch (e: Exception) {
        SwitchOutcome.Failure(AuthError.Unreachable(e))
      }
    }
  }
}