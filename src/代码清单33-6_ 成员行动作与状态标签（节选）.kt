    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      TextButton(onClick = { actions.onRoles(member) }, enabled = !busy) { Text(text = "角色") }
      TextButton(onClick = { actions.onEdit(member) }, enabled = !busy) { Text(text = "编辑") }
      TextButton(onClick = { actions.onToggleStatus(member) }, enabled = !busy) {
        Text(text = if (member.status == TenantMemberStatus.suspended) "恢复" else "挂起")
      }
      TextButton(onClick = { actions.onDelete(member) }, enabled = !busy) { Text(text = "删除") }
    }