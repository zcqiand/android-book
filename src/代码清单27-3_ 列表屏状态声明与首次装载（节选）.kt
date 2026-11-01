  var keyword by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf(ReceiptFilter.All) }
  val selected = remember { mutableStateListOf<String>() }

  LaunchedEffect(Unit) { vm.load(filter, keyword) }