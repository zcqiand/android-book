/** 成员状态中文标签（invitee/suspended/disabled 口径直译）。 */
private fun statusLabel(status: TenantMemberStatus): String =
    when (status) {
      TenantMemberStatus.active -> "活跃"
      TenantMemberStatus.invited -> "已邀请"
      TenantMemberStatus.suspended -> "已挂起"
      TenantMemberStatus.disabled -> "已停用"
    }