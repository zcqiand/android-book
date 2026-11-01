  /**
   * 切租户收编（swift adoptSwitch 同位）：身份位 + 过期时刻（SwitchTenantResponse.expiresAt）；token 对已由 seam 直写
   * TokenHolder。
   */
  fun adoptTenant(tenantId: String, expiresAt: OffsetDateTime? = null) {
    prefs.putString(KEY_TENANT_ID, tenantId)
    if (expiresAt != null) {
      prefs.putString(KEY_EXPIRES_AT, expiresAt.toString())
    } else {
      prefs.remove(KEY_EXPIRES_AT)
    }
  }

  fun clearSession() {
    prefs.remove(KEY_USERNAME)
    prefs.remove(KEY_TENANT_ID)
    prefs.remove(KEY_EXPIRES_AT)
    tokens.save(null, null)
  }