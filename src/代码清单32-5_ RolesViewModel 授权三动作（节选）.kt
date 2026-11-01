  /** 已选角色的菜单授权（M00.F04 详情页段；menuIds 后端顺序不保证——消费端一律 Set 语义）。 */
  private val _grants = MutableStateFlow<RoleMenuGrant?>(null)
  val grants: StateFlow<RoleMenuGrant?> = _grants.asStateFlow()

  /** 读角色授权（I02）：GET …/roles/{roleId}/menus → RoleMenuGrant 聚合；menuIds 顺序不保证（消费端 Set 语义）。 */
  suspend fun loadGrants(roleID: Uuid): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法加载菜单授权")
    return runOp("加载菜单授权失败") { _grants.value = seams.listGrants(tenant, roleID.toString()) }
  }

  /** 保存授权（I03）：PUT 幂等全量替换，授权态以响应为准（响应顺序不保证照存不重排——REQ-011 探针实证）。 */
  suspend fun saveGrants(roleID: Uuid, menuIds: List<String>): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法保存菜单授权")
    return runOp("保存菜单授权失败") {
      _grants.value =
          seams.setGrants(tenant, roleID.toString(), SetSysRoleMenusRequest(menuIds = menuIds))
    }
  }

  /** 清空授权（I04，危险操作）：DELETE 204 空 body——本地聚合落地为空（同后端 GET 语义 menuIds=[]；updatedAt 本地时钟 仅作占位，无消费方）。 */
  suspend fun clearGrants(roleID: Uuid): Boolean {
    val tenant = tenantId() ?: return failFast("未选择租户，无法清空菜单授权")
    return runOp("清空菜单授权失败") {
      seams.clearGrants(tenant, roleID.toString())
      _grants.value =
          RoleMenuGrant(
              roleId = roleID,
              tenantId = Uuid.parse(tenant),
              menuIds = emptyList(),
              updatedAt = OffsetDateTime.now().toString(),
          )
    }
  }