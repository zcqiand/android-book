/**
 * 租户角色 8 缝（swift RolesViewModel.Seams 同位，M00.F03/M00.F04）：唯一摸 TenantRolesApi/TenantRoleMenusApi
 * 的地方。 租户/角色 id 字符串寻址；list 不传分页（nil 全量）； 非 2xx 手解（生成 client 不抛）→ mapHttpError 抛出；传输异常归一
 * Unreachable（guard 统一护栏，MembersWire 同构）。
 */
fun rolesSeams(
    store: SessionStore,
    tokens: TokenHolder,
): RolesViewModel.Seams {
  return RolesViewModel.Seams(
      listRoles = { tenantId -> guard { listCall(store, tokens, tenantId) } },
      createRole = { tenantId, request -> guard { createCall(store, tokens, tenantId, request) } },
      getRole = { tenantId, roleId -> guard { getCall(store, tokens, tenantId, roleId) } },
      updateRole = { tenantId, roleId, request ->
        guard { updateCall(store, tokens, tenantId, roleId, request) }
      },
      deleteRole = { tenantId, roleId -> guard { deleteCall(store, tokens, tenantId, roleId) } },
      listGrants = { tenantId, roleId ->
        guard { listGrantsCall(store, tokens, tenantId, roleId) }
      },
      setGrants = { tenantId, roleId, request ->
        guard { setGrantsCall(store, tokens, tenantId, roleId, request) }
      },
      clearGrants = { tenantId, roleId ->
        guard { clearGrantsCall(store, tokens, tenantId, roleId) }
      },
  )
}

/** 缝护栏：AuthError 透传 + 任意传输层异常归一 Unreachable（MembersWire 同位）。 */
private inline fun <T> guard(block: () -> T): T =
    try {
      block()
    } catch (e: AuthError) {
      throw e
    } catch (e: Exception) {
      throw AuthError.Unreachable(e)
    }