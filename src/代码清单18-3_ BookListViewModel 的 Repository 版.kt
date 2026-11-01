package com.example.bookshelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
class BookListViewModel @Inject constructor(
    private val repository: BookRepository,
) : ViewModel() {

    // 沿用清单 12-5 的状态形态：私有可写、公开只读
    private val _uiState = MutableStateFlow<BookListUiState>(BookListUiState.Loading)
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    // 唯一剩下的旗标：库里有没有缓存。断网时它是「维持 Content」与「拨 Error」的分水岭
    private var hasCachedBooks = false

    init {
        // 读路径只有这一条收集链：BookListUiState 的四分支建模与 when 穷举沿用清单 12-5
        viewModelScope.launch {
            repository.observeBooks()
                .catch { cause ->
                    _uiState.value = BookListUiState.Error(cause.message ?: "本地库读取失败")
                }
                .collect { books ->
                    hasCachedBooks = books.isNotEmpty()
                    _uiState.value = when {
                        books.isNotEmpty() -> BookListUiState.Content(books)
                        else -> BookListUiState.Loading
                    }
                }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            when (val result = repository.refresh()) {
                // 名单已落库：界面交给 init 里那条收集链，这里无事可做；
                // 空名单写不进库也等不来重发，只能主动拨态（16.5 同款判断）
                is ApiResult.Success ->
                    if (result.data.isEmpty()) _uiState.value = BookListUiState.Empty
                // 失败不清库：库里有缓存就维持 Content，界面照常可用；
                // 库也空着才拨 Error，重试与刷新是同一条路
                is ApiResult.Failure ->
                    if (!hasCachedBooks) {
                        _uiState.value = BookListUiState.Error(
                            reason = result.error.toMessage(),
                            canRetry = true,
                        )
                    }
            }
        }
    }

    fun retry() = refresh()
}

// 统一错误模型翻人话：四个分支各有一句能给界面看的说明（分级细化是第 19 章正题）
fun ApiError.toMessage(): String = when (this) {
    is ApiError.Network -> reason
    is ApiError.Http -> "服务器返回 $code：$message"
    is ApiError.Parse -> "数据解析失败：$reason"
    is ApiError.Unknown -> reason
}
// 运行：Build 工程（Gradle 编译）。（第 17 章清单 17-4 的界面为教学简化版，四态面板自清单 12-6 取回后）界面侧只改两处：取件换 hiltViewModel()（清单 17-4 同款），
// LaunchedEffect 里的加载调用换 viewModel.refresh()；四个面板沿用清单 12-6 一字不动。
// 预期效果: 编译通过；首进页面先「加载中」后名单铺开，行为与第 16 章交付态一致。