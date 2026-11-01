  /** 并发拉成员 + 角色清单（swift async let 同构），成功整表替换。 */
  suspend fun load(): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法加载成员")
    return runOp("加载成员失败") {
      coroutineScope {
        val membersCall = async { seams.listMembers(tenant) }
        val rolesCall = async { seams.listRoles(tenant) }
        _members.value = membersCall.await().items
        _roles.value = rolesCall.await().items
      }
    }
  }

  /** 切换成员状态（挂起/恢复/停用）：以返回体原位替换行。 */
  suspend fun changeStatus(memberID: Uuid, to: TenantMemberStatus): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法切换成员状态")
    return runOp("切换成员状态失败") { replaceRow(seams.changeStatus(tenant, memberID.toString(), to)) }
  }

  /** 邀请成员：响应是嵌套 TenantMemberView，扁平化追加（口径对不上显式失败，不静默兜底）。 */
  suspend fun invite(email: String?, mobile: String?): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法邀请成员")
    return runOp("邀请成员失败") {
      val view =
          seams.inviteMember(
              tenant,
              TenantMembersInviteTenantUserRequest(email = email, mobile = mobile),
          )
      val row = flatRow(view) ?: throw AuthError.Server("邀请响应 status 无法映射到成员口径")
      _members.value = _members.value + row
    }
  }