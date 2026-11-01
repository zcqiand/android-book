fun adoptOAuthToken(
    accessToken: String,
    refreshToken: String?,
    tenantId: String,
    expiresIn: Int,
) {
  check(state is SessionState.Ready) { "未登录状态拒绝入账 OAuth token" }
  check(accessToken.isNotBlank()) { "OAuth 入账 access token 不能为空" }
  tokens.save(accessToken, refreshToken)
  prefs.putString(KEY_TENANT_ID, tenantId)
  prefs.putString(KEY_EXPIRES_AT, OffsetDateTime.now().plusSeconds(expiresIn.toLong()).toString())
}