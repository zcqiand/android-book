/**
 * SampleExtViewModel 单测（swift SampleExtTests 同构，M03.F01.I07，REQ-2026-008 T-1）：needsForm 判定 / 必填校验 /
 * 合并语义 / persist 缝，镜像家族 SampleExtFieldsModal + ReportPreviewModal.handleExtSubmit。
 */
class SampleExtViewModelTest {

  private fun makeDef(
      key: String,
      label: String,
      type: ExtFieldDefType = ExtFieldDefType.text,
      required: Boolean? = null,
      source: ExtFieldDefSource? = null,
  ): ExtFieldDef =
      ExtFieldDef(key = key, label = label, type = type, required = required, source = source)

  private fun makeSample(ext: Map<String, String>): Sample =
      Sample(
          id = "s-1",
          tenantId = "t-1",
          receiptId = "r-9",
          sampleCode = "YP-1",
          ext = ext,
          createdAt = "2026-09-29T09:00:00Z",
          updatedAt = "2026-09-29T09:00:00Z",
      )

  private fun nameOf(code: String, extFields: List<ExtFieldDef>): InspectionReportName =
      InspectionReportName(
          code = code,
          name = if (code == "110") "防水" else "混凝土抗压",
          extFields = extFields,
          sortOrder = 1,
          createdAt = "2026-09-29T09:00:00Z",
          updatedAt = "2026-09-29T09:00:00Z",
      )

  private fun vmOf(
      extFields: List<ExtFieldDef>,
      persist: suspend (String, Map<String, String>) -> Unit = { _, _ -> },
  ): SampleExtViewModel =
      SampleExtViewModel(
          reportNamesLoad = { _ -> listOf(nameOf("103", extFields)) },
          persist = persist,
      )

  @Test
  @Fn(["M03.F01.I07"])
  fun `validate blocks on empty required`() {
    var persisted = false
    val vm =
        vmOf(
            listOf(
                makeDef("sampleModel", "型号", required = true),
                makeDef("grade", "等级"),
            )
        ) { _, _ ->
          persisted = true
        }

    kotlinx.coroutines.runBlocking {
      vm.load("103", makeSample(emptyMap()))
      vm.setValue("  ", "sampleModel")
      val ok = vm.save("s-1")
      assertFalse(ok, "必填空白必须阻断")
    }

    assertEquals("必填", vm.validationErrors.value["sampleModel"])
    assertFalse(persisted, "校验不过不得打端点")
  }

  @Test
  @Fn(["M03.F01.I07"])
  fun `save failure surfaces error and keeps draft`() {
    val vm =
        vmOf(listOf(makeDef("sampleModel", "型号", required = true))) { _, _ ->
          throw IllegalStateException("boom")
        }

    kotlinx.coroutines.runBlocking {
      vm.load("103", makeSample(emptyMap()))
      vm.setValue("C40", "sampleModel")
      val ok = vm.save("s-1")
      assertFalse(ok)
    }

    assertTrue(vm.errorMessage.value != null)
    assertFalse(vm.didSave.value)
    assertEquals("C40", vm.draft.value["sampleModel"], "失败后草稿保留可重交")
  }
}