/** 三态过滤行（swift 同款 全部/未提交/已提交 + ✓ 当前项）。 */
@Composable
private fun ReceiptsFilterRow(
    selected: ReceiptFilter,
    isLoading: Boolean,
    onSelect: (ReceiptFilter) -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    ReceiptFilter.entries.forEach { f ->
      TextButton(onClick = { onSelect(f) }, enabled = !isLoading) {
        Text(
            text =
                when (f) {
                  ReceiptFilter.All -> "全部"
                  ReceiptFilter.NotYet -> "未提交"
                  ReceiptFilter.Submitted -> "已提交"
                } + if (selected == f) " ✓" else "",
        )
      }
    }
  }
}