/**
 * 真 seams（swift App 层 APIGlue 同构）：唯一摸生成 Api 类的地方。 非 2xx 手解（生成 client 不抛，expectSuccess 未开）→
 * ApiGlue.mapHttpError； 传输层异常归一 AuthError.Unreachable；login 一律返回 outcome（零 throw，VM 据型映射文案）， 成功把
 * access/refresh 交 TokenHolder（内存）。 lab 无 clientId（登录代理化 REQ-2026-023，走 /api/auth/native-login）。
 */
fun loginSeam(
    store: SessionStore,
    tokens: TokenHolder,
): suspend (String, String) -> LoginOutcome {
  return { username, password ->
    val baseUrl = store.baseUrl
    if (baseUrl == null) {
      LoginOutcome.Failure(AuthError.ClientNotConfigured())
    } else {
      try {
        val authApi =
            AuthApi(
                baseUrl = ApiGlue.normalizeBaseURL(baseUrl),
                httpClientConfig = ApiGlue.bearerClientConfig(tokens),
            )
        val resp = authApi.authNativeLogin(LoginRequest(username = username, password = password))
        if (!resp.success) {
          val bodyText = runCatching { resp.response.bodyAsText() }.getOrNull()
          LoginOutcome.Failure(ApiGlue.mapHttpError(resp.status, bodyText))
        } else {
          handleLoginBody(resp.body(), tokens)
        }
      } catch (e: AuthError) {
        LoginOutcome.Failure(e)
      } catch (e: Exception) {
        LoginOutcome.Failure(AuthError.Unreachable(e))
      }
    }
  }
}

/** 登录 200 体收编：lab LoginResponse.token 必填（生成契约保证非空），token 交内存持有。 租户取首个 my-tenant（当前租户切 换归后刀）。 */
private fun handleLoginBody(body: LoginResponse, tokens: TokenHolder): LoginOutcome {
  tokens.accessToken = body.token
  tokens.refreshToken = body.refreshToken
  return LoginOutcome.Success(
      username = body.user.username,
      accessToken = body.token,
      refreshToken = body.refreshToken,
      tenantId = body.tenants.firstOrNull()?.tenantId,
  )
}