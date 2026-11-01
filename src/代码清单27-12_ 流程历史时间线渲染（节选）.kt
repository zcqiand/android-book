  LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
    items(history, key = { "${it.at}-${it.operator}" }) { h -> HistoryRow(h) }
  }

@Composable
private fun HistoryRow(h: FlowHistoryEntry) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
    Text(text = "${h.at} · ${h.operator}", style = MaterialTheme.typography.bodySmall)
    Text(
        text = "${h.from.value} → ${h.to.value}" + (h.reason?.let { "（$it）" } ?: ""),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}