/**
 * 成员管理 9 缝（swift MembersViewModel.Seams 同位，M01.F02 + M00.F02）：唯一摸 TenantMembersApi/TenantRolesApi
 * 的地方。 租户/成员 id 字符串寻址；list 不传分页（nil 全量）； 非 2xx 手解（生成 client 不抛）→ mapHttpError 抛出；传输异常归一
 * Unreachable（guard 统一护栏，AdminClientsWire 同构）。
 */
fun membersSeams(
    store: SessionStore,
    tokens: TokenHolder,
): MembersViewModel.Seams {
  return MembersViewModel.Seams(
      listMembers = { tenantId -> guard { listCall(store, tokens, tenantId) } },
      listRoles = { tenantId -> guard { rolesCall(store, tokens, tenantId) } },
      assignRoles = { tenantId, userId, roleIds ->
        guard { assignCall(store, tokens, tenantId, userId, roleIds) }
      },
      getMember = { tenantId, userId -> guard { getCall(store, tokens, tenantId, userId) } },
      createMember = { tenantId, request ->
        guard { createCall(store, tokens, tenantId, request) }
      },
      updateMember = { tenantId, userId, request ->
        guard { updateCall(store, tokens, tenantId, userId, request) }
      },
      changeStatus = { tenantId, userId, status ->
        guard { statusCall(store, tokens, tenantId, userId, status) }
      },
      deleteMember = { tenantId, userId -> guard { deleteCall(store, tokens, tenantId, userId) } },
      inviteMember = { tenantId, request ->
        guard { inviteCall(store, tokens, tenantId, request) }
      },
  )
}

/** 缝护栏：AuthError 透传 + 任意传输层异常归一 Unreachable（AdminClientsWire 同位）。 */
private inline fun <T> guard(block: () -> T): T =
    try {
      block()
    } catch (e: AuthError) {
      throw e
    } catch (e: Exception) {
      throw AuthError.Unreachable(e)
    }