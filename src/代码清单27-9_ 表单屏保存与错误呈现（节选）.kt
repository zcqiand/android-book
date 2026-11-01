      Button(
          onClick = {
            saving = true
            error = null
            scope.launch {
              val result = runCatching {
                vm.fields = fields
                vm.save(target.id, if (target.id == null) null else target.fields)
              }
              saving = false
              result.onSuccess { onSaved() }.onFailure { f -> error = f.message ?: "保存失败" }
            }
          },
          enabled = !saving,
      ) {
        Text(text = if (saving) "保存中…" else "保存")
      }
      TextButton(onClick = onCancel, enabled = !saving) { Text(text = "取消") }