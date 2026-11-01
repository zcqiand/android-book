  /** 启动自愈：持久化会话先乐观上屏，whoami 校验——失败（401/网络）清密回 needsLogin（不静默留死会话）。 */
  suspend fun restore() {
    _session.value = store.state
    if (store.state !is SessionState.Ready) {
      return
    }
    val who =
        try {
          seams.whoami()
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          null
        }
    if (who == null) {
      store.clearSession()
      _session.value = store.state
      return
    }
    _user.value = who
  }

  suspend fun logout() {
    runCatching { seams.logout() }
    store.clearSession()
    _user.value = null
    _tenants.value = emptyList()
    _session.value = store.state
    _phase.value = AuthPhase.Idle
  }