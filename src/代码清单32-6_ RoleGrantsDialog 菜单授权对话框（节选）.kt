@Composable
internal fun RoleGrantsDialog(
    role: SysRole,
    vm: RolesViewModel,
    listMenus: suspend (String) -> List<SysMenu>,
    busy: Boolean,
    onDismiss: () -> Unit,
) {
  val scope = androidx.compose.runtime.rememberCoroutineScope()
  val phase by vm.phase.collectAsState()
  var state by remember { mutableStateOf(GrantsUiState()) }
  var seeded by remember { mutableStateOf(false) }

  GrantsLoadEffect(
      role = role,
      vm = vm,
      listMenus = listMenus,
      onLoaded = { menus, error ->
        if (menus != null) state = state.copy(menus = menus)
        if (error != null) state = state.copy(menusError = error)
      },
      onSeeded = {
        state = state.copy(selected = it)
        seeded = true
      },
  )

  AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text(text = "菜单授权：${role.roleCode}") },
      text = {
        GrantsBody(
            state = state,
            busy = busy,
            failed = phase as? RolesViewModel.Phase.Failed,
            onToggle = { id, on ->
              state = state.copy(selected = if (on) state.selected + id else state.selected - id)
            },
        )
      },
      confirmButton = {
        GrantsConfirmSection(
            role = role,
            vm = vm,
            state = state,
            busy = busy,
            onSelected = { state = state.copy(selected = it) },
        )
      },
      dismissButton = { TextButton(onClick = onDismiss) { Text(text = "关闭") } },
  )
}