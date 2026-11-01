package com.example.asyncbookpage

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Book(val id: String, val title: String)

// 三态建模：四个分支各带各的数据，手法同第 9 章清单 9-6，语法不赘述
sealed interface BookListUiState {
    data object Loading : BookListUiState
    data class Content(val books: List<Book>) : BookListUiState
    data object Empty : BookListUiState
    data class Error(val reason: String, val canRetry: Boolean = true) : BookListUiState
}

// 假网络层：delay 顶替真实请求时长，两只开关分别制造空名单与失败，
// 三态各自的验收全靠它们亲手触发
class FakeBookApi {
    var returnEmpty = false
    var failOnNext = false

    suspend fun fetchBookList(): List<Book> {
        delay(1000) // 模拟弱网：请求在途一秒
        if (failOnNext) throw IllegalStateException("网络在途中断了")
        if (returnEmpty) return emptyList()
        return listOf(
            Book("b-001", "Compose 入门"),
            Book("b-002", "布局进阶"),
            Book("b-003", "状态管理"),
        )
    }
}

class BookListViewModel(
    private val api: FakeBookApi = FakeBookApi()
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookListUiState>(BookListUiState.Loading)
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    // 任务挂 viewModelScope（12.3 的落地形态）：页面永久退出触发 onCleared 时
    // 作用域整体取消，任务在下个挂起点停步
    fun loadBooks() {
        _uiState.value = BookListUiState.Loading
        viewModelScope.launch {
            try {
                val books = api.fetchBookList()
                _uiState.value = if (books.isEmpty()) {
                    BookListUiState.Empty
                } else {
                    BookListUiState.Content(books)
                }
            } catch (cause: IllegalStateException) {
                // 错误进状态而不是抛给界面：界面只认 uiState 一个事实源
                _uiState.value = BookListUiState.Error(cause.message ?: "加载失败")
            } finally {
                // 完成、失败、被取消三条路径共同的必经站：12.6 靠它验收「人走任务停」
                Log.d("BookListViewModel", "加载任务收尾")
            }
        }
    }

    fun retry() = loadBooks()
}
// 预期效果: 本清单为逻辑层，编译通过即可；界面接线见清单 12-6。