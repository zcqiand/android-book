  private val _phase = MutableStateFlow<Phase>(Phase.Idle)
  val phase: StateFlow<Phase> = _phase.asStateFlow()

  /** 租户全量清单（AC-1 渲染；失败保持旧值不兜底空数组假象）。 */
  private val _tenants = MutableStateFlow<List<Tenant>>(emptyList())
  val tenants: StateFlow<List<Tenant>> = _tenants.asStateFlow()

  /** 拉取租户全量清单（I01：list 不传分页，0-indexed 传 null 全量同族口径）。 */
  suspend fun load(): Boolean = runOp("加载租户失败") { _tenants.value = seams.list().items }

  /** 创建租户（I02，tenantKey 重复 409 Q3）。成功追加行（不重拉，AC-2）。 */
  suspend fun create(request: CreateTenantRequest): Boolean =
      runOp("创建租户失败") { _tenants.value = _tenants.value + seams.create(request) }

  /** 更新租户（I03，partial 请求：name / status 字符串枚举）。成功原位替换该行（不重拉，AC-3）。 */
  suspend fun update(id: Uuid, request: UpdateTenantRequest): Boolean =
      runOp("更新租户失败") { replaceRow(seams.update(id, request)) }

  /** 删除租户（I04，级联危险操作：App 层确认后才进这里）。成功原位移除该行（AC-2）。 */
  suspend fun deleteTenant(id: Uuid): Boolean =
      runOp("删除租户失败") {
        seams.delete(id)
        _tenants.value = _tenants.value.filterNot { it.id == id }
      }

  private fun replaceRow(updated: Tenant) {
    _tenants.value = _tenants.value.map { if (it.id == updated.id) updated else it }
  }

  private inline fun runOp(failureLabel: String, block: () -> Unit): Boolean =
      try {
        _phase.value = Phase.Busy
        block()
        _phase.value = Phase.Idle
        true
      } catch (e: CancellationException) {
        throw e
      } catch (e: AuthError) {
        _phase.value = Phase.Failed(e.message ?: "$failureLabel（未知错误）")
        false
      } catch (e: Exception) {
        _phase.value = Phase.Failed("$failureLabel：${e.message ?: "未知错误"}")
        false
      }