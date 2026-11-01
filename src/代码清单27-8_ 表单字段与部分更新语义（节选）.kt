/** 表单错误：必填集不齐 fail-fast，不打端点（§1 禁兜底同源，swift ReceiptFormError 同位）。 */
class ReceiptFormError : Exception("必填项未填齐")

data class ReceiptFormFields(
    val contractId: String = "",
    val commissionCode: String = "",
    val commissionDate: String = "",
    val categoryCode: String = "",
    val receivedBy: String = "",
    val sampleSource: String = "",
    val testCategory: String = "",
) {
  /** 必填集字段名 → 值（validate 与 PATCH diff 共用一份遍历，防两处漂移）。 */
  fun entries(): List<Pair<String, String>> =
      listOf(
          "contractId" to contractId,
          "commissionCode" to commissionCode,
          "commissionDate" to commissionDate,
          "categoryCode" to categoryCode,
          "receivedBy" to receivedBy,
          "sampleSource" to sampleSource,
          "testCategory" to testCategory,
      )
}

  /** 必填集校验：trim 后非空才算有值；缺项逐条进 validationErrors（UI 逐项标错）。 */
  fun validate(): Boolean {
    validationErrors = fields.entries().filter { it.second.isBlank() }.map { it.first }
    return validationErrors.isEmpty()
  }

  /** PATCH 语义：只携带与 original 不同的字段；清空（含空白归一后）也是变更。 */
  fun makeUpdateRequest(original: ReceiptFormFields): UpdateSampleReceiptRequest {
    requireValid()
    return UpdateSampleReceiptRequest(
        contractId = changed(fields.contractId, original.contractId),
        commissionCode = changed(fields.commissionCode, original.commissionCode),
        commissionDate = changed(fields.commissionDate, original.commissionDate),
        categoryCode = changed(fields.categoryCode, original.categoryCode),
        receivedBy = changed(fields.receivedBy, original.receivedBy),
        sampleSource = changed(fields.sampleSource, original.sampleSource),
        testCategory = changed(fields.testCategory, original.testCategory),
    )
  }

  /** 持久化路由：id 缺 → create；id 有 → update（PATCH，diff 基准 = original）。 */
  suspend fun save(id: String?, original: ReceiptFormFields?): SampleReceipt =
      if (id == null) {
        persist(null, makeCreateRequest(), null)
      } else {
        persist(id, null, makeUpdateRequest(original ?: ReceiptFormFields()))
      }

  private fun requireValid() {
    if (!validate()) {
      throw ReceiptFormError()
    }
  }

  private fun changed(now: String, before: String): String? = if (now == before) null else now