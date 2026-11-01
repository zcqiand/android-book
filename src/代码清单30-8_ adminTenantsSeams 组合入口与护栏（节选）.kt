/**
 * 平台 admin 租户 4 缝（swift AdminTenantsViewModel.Seams 同位，M00.F01）：唯一摸 AdminTenantsApi 的地方。 list 不传分页
 * （null 全量，0-indexed 同族口径）； UUID id 寻址（Q1），缝收 Uuid、生成 API 面收 String 在此转换； 非 2xx 手解（生成 client 不抛）→
 * mapHttpError 抛出；传输异常归一 Unreachable（guard 统一护栏，RolesWire 同构）。
 */
fun adminTenantsSeams(
    store: SessionStore,
    tokens: TokenHolder,
): AdminTenantsViewModel.Seams {
  return AdminTenantsViewModel.Seams(
      list = { guard { listCall(store, tokens) } },
      create = { request -> guard { createCall(store, tokens, request) } },
      update = { id, request -> guard { updateCall(store, tokens, id, request) } },
      delete = { id -> guard { deleteCall(store, tokens, id) } },
  )
}

/** 缝护栏：AuthError 透传 + 任意传输层异常归一 Unreachable（RolesWire 同位）。 */
private inline fun <T> guard(block: () -> T): T =
    try {
      block()
    } catch (e: AuthError) {
      throw e
    } catch (e: Exception) {
      throw AuthError.Unreachable(e)
    }