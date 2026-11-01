@Composable
fun TenantsScreen(onBack: () -> Unit, store: SessionStore, tokens: TokenHolder) {
  val scope = rememberCoroutineScope()
  val vm = remember { AdminTenantsViewModel(adminTenantsSeams(store, tokens)) }
  val tenants by vm.tenants.collectAsState()
  val phase by vm.phase.collectAsState()
  val busy = phase is AdminTenantsViewModel.Phase.Busy
  val failed = phase as? AdminTenantsViewModel.Phase.Failed
  var dialogs by remember { mutableStateOf(TenantDialogTargets()) }

  Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
    TenantsHeader(
        onBack = onBack,
        busy = busy,
        onCreate = { dialogs = dialogs.copy(creating = true) },
    )
    Spacer(modifier = Modifier.height(8.dp))
    if (tenants.isEmpty()) {
      Text(
          text = if (busy) "加载中…" else "无租户",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    TenantsList(tenants = tenants, busy = busy, onEdit = { dialogs = dialogs.copy(editing = it) })
    Text(
        text = "共 ${tenants.size} 个 · status 切换即生效（active/suspended）",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    failed?.let {
      Spacer(modifier = Modifier.height(8.dp))
      Text(text = it.message, color = MaterialTheme.colorScheme.error)
    }
  }

  TenantDialogHosts(
      targets = dialogs,
      wiring =
          TenantWiring(
              vm = vm,
              busy = busy,
              failed = failed,
              onDismiss = { dialogs = TenantDialogTargets() },
          ),
  )

  LaunchedEffect(Unit) { vm.load() }
}