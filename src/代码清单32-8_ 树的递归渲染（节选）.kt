/** 树只读渲染（递归缩进；编辑/移动/删除回调上抛）。 */
@Composable
private fun MenusTree(
    tree: List<MenuNode>,
    menus: List<SysMenu>,
    busy: Boolean,
    actions: MenuRowActions,
) {
  LazyColumn(modifier = Modifier.fillMaxWidth()) {
    tree.forEach { root ->
      item(key = root.menu.id.toString()) { menuNodeRows(root, menus, 0, busy, actions) }
    }
  }
}

/** 树递归行：标题 + 类型/排序副行 + 编辑/上移/下移/删除（根节点不提供上下移）。 */
@Composable
private fun menuNodeRows(
    node: MenuNode,
    menus: List<SysMenu>,
    depth: Int,
    busy: Boolean,
    actions: MenuRowActions,
) {
  val m = node.menu
  Column(modifier = Modifier.fillMaxWidth().padding(start = (depth * 16).dp, top = 4.dp)) {
    Text(text = m.title, style = MaterialTheme.typography.bodyLarge)
    Text(
        text = "${m.type} · 排序 ${m.sortOrder}" + if (m.status == 1) "" else " · 停用",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      TextButton(onClick = { actions.onEdit(m) }, enabled = !busy) { Text(text = "编辑") }
      if (parentKeyOf(m).isNotEmpty()) {
        TextButton(onClick = { actions.onMoveUp(m) }, enabled = !busy) { Text(text = "上移") }
        TextButton(onClick = { actions.onMoveDown(m) }, enabled = !busy) { Text(text = "下移") }
      }
      TextButton(onClick = { actions.onDelete(m) }, enabled = !busy) { Text(text = "删除") }
    }
  }
  node.children.forEach { child -> menuNodeRows(child, menus, depth + 1, busy, actions) }
}