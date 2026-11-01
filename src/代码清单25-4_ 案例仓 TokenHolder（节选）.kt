/** token 内存持有（进程内即时生效位；持久化归 TokenStoring，启动时由 UI 预载进来）。 */
class TokenHolder {
  @Volatile var accessToken: String? = null

  @Volatile var refreshToken: String? = null
}