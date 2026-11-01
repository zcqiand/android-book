fun clearSession() {
  prefs.remove(KEY_USERNAME)
  prefs.remove(KEY_TENANT_ID)
  prefs.remove(KEY_EXPIRES_AT)
  tokens.save(null, null)
}