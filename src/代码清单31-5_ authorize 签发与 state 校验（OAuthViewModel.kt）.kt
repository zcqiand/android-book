suspend fun authorize(): Boolean {
  val clientId = store.clientId?.takeIf { it.isNotBlank() } ?: return false
  val state = UUID.randomUUID().toString()
  pendingState = state
  return try {
    _phase.value = Phase.Busy
    val response = seams.authorize(clientId, REDIRECT_URI, DEFAULT_SCOPE, state)
    if (response.state != state) {
      clearIssued()
      _phase.value = Phase.Failed("state 回传不一致（疑似 CSRF），已丢弃授权码")
      false
    } else {
      _lastCode.value = response.code
      _lastState.value = response.state
      _phase.value = Phase.Idle
      true
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: AuthError) {
    clearIssued()
    _phase.value = Phase.Failed(e.message ?: "签发授权码失败（未知错误）")
    false
  } catch (e: Exception) {
    clearIssued()
    _phase.value = Phase.Failed("签发授权码失败：${e.message ?: "未知错误"}")
    false
  }
}