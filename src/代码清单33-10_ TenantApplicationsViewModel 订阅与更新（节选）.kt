  /**
   * 订阅（I02）：clientId 必填（oauth_client FK 目标，未知 → 404 如实呈现； 重复订阅后端 400 裸 SQL 泄漏——红字如实呈现，
   * 不做前置重名校验）。 expireTime 可空。成功追加行（AC-3）。
   */
  suspend fun subscribe(clientId: String, expireTime: java.time.OffsetDateTime?): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法订阅应用")
    return runOp("订阅应用失败") {
      val created =
          seams.subscribe(
              tenant,
              SubscribeTenantApplicationRequest(
                  clientId = clientId,
                  expireTime = expireTime?.toString(),
              ),
          )
      _applications.value = _applications.value + created
    }
  }

  /** 更新订阅（I03）：PATCH partial。status 0=停用 1=启用（同族口径）；expireTime 不传不改（CT I76 实证）。成功以响应原位替换行（AC-4）。 */
  suspend fun update(
      clientId: String,
      status: Int?,
      expireTime: java.time.OffsetDateTime?,
  ): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法更新订阅")
    return runOp("更新订阅失败") {
      replaceRow(
          seams.update(
              tenant,
              clientId,
              UpdateTenantApplicationRequest(
                  status = status ?: 0,
                  expireTime = expireTime?.toString(),
              ),
          )
      )
    }
  }