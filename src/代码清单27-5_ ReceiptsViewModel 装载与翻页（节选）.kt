  /**
   * 回第 1 页整表替换（swift load 同构）；filter/keyword 变更经此入查询（keyword trim、空白归 null）；flowStatus
   * 预设钉环节（分配队列等复用，M03.F02.I01）。
   */
  suspend fun load(
      filter: ReceiptFilter = query.filter,
      keyword: String? = query.keyword,
      flowStatus: FlowStatus? = query.flowStatus,
  ) {
    query =
        query.copy(
            page = ReceiptsPaging.DEFAULT_PAGE,
            filter = filter,
            keyword = keyword?.trim()?.takeIf { it.isNotEmpty() },
            flowStatus = flowStatus,
        )
    fetch(reset = true)
  }

  /** 追加下一页（swift loadNextPage 同构）；空页/失败回滚页码，hasMore 停止。 */
  suspend fun loadNextPage() {
    query = query.copy(page = query.page + 1)
    fetch(reset = false)
  }

  private suspend fun fetch(reset: Boolean) {
    _isLoading.value = true
    _error.value = null
    val requestedPage = query.page
    val fetched =
        try {
          seams.list(query)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          _error.value = e.message ?: "加载失败"
          if (!reset) {
            query = query.copy(page = max(ReceiptsPaging.DEFAULT_PAGE, requestedPage - 1))
          }
          _isLoading.value = false
          return
        }
    when {
      reset -> _items.value = fetched
      fetched.isEmpty() -> {
        query = query.copy(page = max(ReceiptsPaging.DEFAULT_PAGE, requestedPage - 1))
        _hasMore.value = false
        _isLoading.value = false
        return
      }
      else -> _items.value = _items.value + fetched
    }
    _hasMore.value = fetched.size >= query.pageSize
    _isLoading.value = false
  }