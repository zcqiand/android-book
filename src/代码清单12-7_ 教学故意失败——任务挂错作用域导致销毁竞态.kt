package com.example.asyncbookpage

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// 错误形态：进程级作用域，活得比任何页面都长。「界面销毁任务照跑」
// 看似是优点，实则是取消永远够不着它
object AppTaskScope : CoroutineScope by CoroutineScope(Job())

class LeakyBookViewModel(
    private val api: FakeBookApi = FakeBookApi()
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookListUiState>(BookListUiState.Loading)
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    fun loadBooks() {
        // 漏点在 launch 的接收者：AppTaskScope 而非 viewModelScope。
        // 页面销毁触发 onCleared 时，取消令牌传不到这个任务上
        AppTaskScope.launch {
            try {
                val books = api.fetchBookList()
                _uiState.value = BookListUiState.Content(books)
                Log.d("LeakyBook", "名单已写入，但界面可能早已不在")
            } catch (cause: IllegalStateException) {
                _uiState.value = BookListUiState.Error(cause.message ?: "加载失败")
            }
        }
    }
}
// 复现步骤：把清单 12-6 的 BookListViewModel 换成本类，FakeBookApi 的 delay 改成 3000，
// 进页面后立刻按返回键。
// 预期效果: 三秒后 logcat 仍出现「名单已写入，但界面可能早已不在」，任务没死，写给了一个没人看的界面；它还拽着 ViewModel 与状态不放，白做的更新一次接一次。