      ReceiptsFilterRow(
          selected = filter,
          isLoading = isLoading,
          onSelect = { f ->
            filter = f
            scope.launch { vm.load(f, keyword) }
          },
      )