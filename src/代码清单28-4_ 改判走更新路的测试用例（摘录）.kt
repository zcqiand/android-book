  @Test
  @Fn(["M03.F03.I03"])
  fun `verdict revision with existing record goes update`() {
    val vm =
        DataEntryViewModel(
            catalogLoad = { Pair(listOf(sample()), listOf(parameter())) },
            recordsLoad = { listOf(record(verdict = "合格")) },
            persist = { id, create, update ->
              assertNull(create, "已有记录不许走 create")
              assertEquals("tr-1", id, "update 必须携带既有记录 id")
              assertEquals("s-1", update?.sampleId)
              assertEquals("P-CE", update?.parameterCode)
              assertEquals("47.8", update?.result, "改判连带改值随 body")
              assertEquals("不合格", update?.verdict, "改判 verdict 必须随更新请求体")
              record(result = "47.8", verdict = "不合格")
            },
        )
    kotlinx.coroutines.runBlocking { vm.load("r-1") }
    vm.selectedSampleId = "s-1"
    vm.selectedParameterCode = "P-CE"
    vm.fillFromExisting()
    vm.result = "47.8"
    vm.verdict = "不合格"

    val saved = kotlinx.coroutines.runBlocking { vm.save() }

    assertEquals("不合格", saved?.verdict)
    assertNull(vm.errorMessage.value)
  }