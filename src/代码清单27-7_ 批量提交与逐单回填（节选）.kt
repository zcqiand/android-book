  @Composable
  internal fun ReceiptsActSection(
      flowVm: ReceivingFlowViewModel,
      listVm: ReceiptsViewModel,
      selected: SnapshotStateList<String>,
  ) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    ReceiptsActBar(
        error = error,
        selectedCount = selected.size,
        busy = busy,
        onSubmit = {
          scope.launch {
            busy = true
            val result = runCatching { flowVm.perform(FlowAction.submit, selected.toList()) }
            busy = false
            result
                .onSuccess { results ->
                  listVm.apply(results)
                  selected.clear()
                  error =
                      results
                          .filterNot { it.ok }
                          .joinToString("；") { "${it.id}：${it.message ?: "操作失败"}" }
                          .ifEmpty { null }
                }
                .onFailure { f -> error = f.message ?: "提交失败" }
          }
        },
    )
  }