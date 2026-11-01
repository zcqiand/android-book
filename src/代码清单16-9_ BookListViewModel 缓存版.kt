import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class BookListViewModel(
    private val api: FakeBookApi,
    private val dao: BookDao
) : ViewModel() {

    // 沿用清单 12-5 的状态形态：私有可写、公开只读
    private val _uiState = MutableStateFlow<BookListUiState>(BookListUiState.Loading)
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    // 本次 refresh 是否已失败：决定「有缓存时维持 Content」还是「直接拨 Error」
    private var refreshFailed = false
    // 本次 refresh 是否已成功：区分「成功但名单为空」与「还没结果」
    private var refreshSucceeded = false
    // 库里有没有缓存：离线兜底的分水岭，决定错误面板是否顶上来
    private var hasCachedBooks = false

    init {
        // 一进页面就拉一次网络。比第 12 章多出这一处 init 触发（界面侧 LaunchedEffect
        // 也会触发一次，首帧双触发），属刻意双保险：配置变更重建时 LaunchedEffect
        // 会重跑，init 保证极端时序下首帧也有数据
        refresh()
        // 界面状态由库驱动，不再由网络回调驱动：
        // observeAll 是响应式查询，写库即刷；网络成败只负责往库里灌数
        viewModelScope.launch {
            dao.observeAll()
                .map { rows -> rows.map(BookEntity::toBook) }
                .catch { cause ->
                    _uiState.value = BookListUiState.Error(cause.message ?: "本地库读取失败")
                }
                .collect { books ->
                    hasCachedBooks = books.isNotEmpty()
                    _uiState.value = when {
                        books.isNotEmpty() -> BookListUiState.Content(books)
                        refreshFailed -> BookListUiState.Error("网络不可用，本地也没有缓存", canRetry = true)
                        refreshSucceeded -> BookListUiState.Empty
                        else -> BookListUiState.Loading
                    }
                }
        }
    }

    fun refresh() {
        // 每次拉取前重置旗标，让旗标语义严格对应「本次」refresh 的结果
        refreshFailed = false
        refreshSucceeded = false
        viewModelScope.launch {
            try {
                val books = api.fetchBookList()
                // 网络结果先灌库再谈界面：灌库动作会触发 observeAll 自动重发
                dao.upsertAll(books.map(Book::toEntity))
                refreshSucceeded = true
                if (books.isEmpty()) {
                    // 空名单写不进库、也等不来重发（表没变 Flow 不重发），直接拨状态
                    _uiState.value = BookListUiState.Empty
                }
            } catch (cause: IllegalStateException) {
                refreshFailed = true
                // 库里有缓存就维持 Content 不动，离线兜底；
                // 库里也没数据时才拨 Error，retry() 重新走 refresh
                if (!hasCachedBooks) {
                    _uiState.value = BookListUiState.Error(cause.message ?: "网络在途中断了", canRetry = true)
                }
            }
        }
    }

    // 失败重试与刷新是同一条路：都在网络层重拉、灌库，界面交给 observeAll
    fun retry() = refresh()

    // 教学临时装置：手工写一行进库，验证「写库即刷」；验收完即删
    fun insertDemoBook() {
        viewModelScope.launch {
            dao.upsertAll(
                listOf(BookEntity(id = "demo-${System.currentTimeMillis()}", title = "写库即刷演示"))
            )
        }
    }
}
// 运行：Build 工程（Gradle 编译）。本清单为逻辑层，编译通过即可；界面接线见清单 16-10。
// 预期效果: 编译通过；首次运行先「加载中」后名单铺开；重启直接铺开（缓存生效）。