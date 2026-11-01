package com.example.bookshelf

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// 第一处：全应用的注入容器入口。Hilt 在编译期据此生成根组件，
// 三个注解里唯一一个漏写后整个体系直接失效的，其余注解都挂在它的树下
@HiltAndroidApp
class BookApplication : Application()

// 第二处：Activity 打上入口标记，Hilt 才能在 onCreate 之前完成成员与 ViewModel 的装配
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 界面细节不在本章范围，这里只关心 BookListScreen 从哪拿到 ViewModel
        setContent { BookListScreen() }
    }
}

// 第三处：构造注入。依赖全部声明在构造器参数里，清单 17-1 里「自取」的
// 两行彻底消失；Hilt 据此生成默认工厂，ViewModel 不再需要手写 Factory
@HiltViewModel
class BookListViewModel @Inject constructor(
    private val api: BookApi,
    private val dao: BookDao,
) : ViewModel() {
    private val uiState = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = uiState

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            uiState.value = try {
                // 结构化并发语义沿用第 12 章；取消放行的写法沿用第 15 章 apiCall 形态。
                // 完整统一错误模型（ApiError/ApiResult/apiCall）的接入随案例章合流——
                // 此处 catch(Exception) 直译是改造教学示意，非第 15 章口径（调用面禁止自拼 try-catch）
                val books = api.fetchBookList()
                dao.upsertAll(books.map { BookEntity(it.id, it.title) })
                UiState.Success(books)
            } catch (e: CancellationException) {
                throw e // 取消不是故障：上抛让协程正常收尾，不误报成界面错误
            } catch (e: Exception) {
                UiState.Error(e.message ?: "网络与缓存均不可用")
            }
        }
    }
}

// UI 侧取用一行：hiltViewModel() 按当前导航回退栈定位并注入 ViewModel
@Composable
fun BookListScreen(viewModel: BookListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        is UiState.Loading -> Text("加载中…")
        is UiState.Error -> Text("出错了：${s.message}")
        is UiState.Success -> Text("已载入 ${s.books.size} 本图书")
    }
}
// 运行：与清单 17-2/17-3 一同落地后编译并运行应用。
// 预期效果: 编译通过；列表加载行为与改造前一致，构造器签名即是这份 ViewModel 的完整依赖清单。