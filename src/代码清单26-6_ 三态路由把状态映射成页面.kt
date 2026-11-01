  val session by vm.session.collectAsState()
  val user by vm.user.collectAsState()
  // 就绪后子屏路由（null=账户页）：receipts=接样单 / assign=任务分配 / dataentry=数据录入
  var screen by remember { mutableStateOf<String?>(null) }

  // 启动自愈：持久化会话 whoami 校验，失败即清密回登录
  LaunchedEffect(Unit) { vm.restore() }

  when (val s = session) {
    is SessionState.NeedsSetup ->
        ConfigScreen(
            onSave = { baseUrl ->
              store.saveConfig(baseUrl)
              vm.refreshSession()
            },
        )
    is SessionState.NeedsLogin ->
        LoginScreen(
            vm = vm,
            onReconfigure = { vm.reconfigure() },
        )
    is SessionState.Ready ->
        when (screen) {
          "receipts" -> ReceiptsScreen(onBack = { screen = null }, store = store, tokens = tokens)
          "assign" -> AssignQueueScreen(onBack = { screen = null }, store = store, tokens = tokens)
          "dataentry" ->
              DataEntryQueueScreen(onBack = { screen = null }, store = store, tokens = tokens)
          "report" -> ReportHomeScreen(onBack = { screen = null }, store = store, tokens = tokens)
          else ->
              AccountScreen(
                  vm = vm,
                  ready = s,
                  user = user,
                  onOpen = { screen = it },
                  onLogout = { scope.launch { vm.logout() } },
              )
        }
  }