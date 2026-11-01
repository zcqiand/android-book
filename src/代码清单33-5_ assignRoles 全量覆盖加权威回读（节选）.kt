  /** 分配角色：PUT 全量覆盖提交勾选集合，再 getMember 回读原位替换（PUT 响应 status 不可信）。 */
  suspend fun assignRoles(roleIds: List<String>, memberID: Uuid): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法分配角色")
    return runOp("分配角色失败") {
      seams.assignRoles(tenant, memberID.toString(), roleIds)
      replaceRow(seams.getMember(tenant, memberID.toString()))
    }
  }