  LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
    items(items, key = { it.id }) { r ->
      ReceiptsRow(
          r = r,
          checked = r.id in selected,
          onToggle = {
            if (r.id in selected) {
              selected.remove(r.id)
            } else {
              selected.add(r.id)
            }
          },
          onOpen = onOpen,
      )
    }
  }