/** token 存取缝（swift TokenStoring 同构）：core 不摸存储实现，测试用内存 fake。 */
interface TokenStoring {
  fun loadAccess(): String?

  fun loadRefresh(): String?

  fun save(accessToken: String?, refreshToken: String?)
}

sealed interface SessionState {
  data object NeedsSetup : SessionState

  data object NeedsLogin : SessionState

  data class Ready(val username: String, val tenantId: String?) : SessionState
}

class SessionStore(private val prefs: PreferencesStore, private val tokens: TokenStoring) {

  val state: SessionState
    get() =
        when {
          !isConfigured -> SessionState.NeedsSetup
          username.isNullOrBlank() || !hasToken -> SessionState.NeedsLogin
          else -> SessionState.Ready(username = username!!, tenantId = tenantId)
        }

  val hasToken: Boolean
    get() = tokens.loadAccess() != null

  /** 收编登录结果：会话身份进 prefs，token 进 TokenStoring（token 必非空——lab LoginResponse.token 为必填字段）。 */
  fun adoptLogin(username: String, tenantId: String?, accessToken: String, refreshToken: String?) {
    prefs.putString(KEY_USERNAME, username)
    if (tenantId != null) {
      prefs.putString(KEY_TENANT_ID, tenantId)
    } else {
      prefs.remove(KEY_TENANT_ID)
    }
    tokens.save(accessToken, refreshToken)
  }

  fun clearSession() {
    prefs.remove(KEY_USERNAME)
    prefs.remove(KEY_TENANT_ID)
    tokens.save(null, null)
  }
}