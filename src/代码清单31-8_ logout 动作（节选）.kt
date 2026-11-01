suspend fun logout() {
  runCatching { seams.logout() }
  store.clearSession()
  _user.value = null
  _tenants.value = emptyList()
  _session.value = store.state
  _phase.value = AuthPhase.Idle
}