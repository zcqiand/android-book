package com.example.navresultdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// 收发两端共用的通道键：这个字符串若散写，拼错不报错、不崩，只是读端
// 永远收到默认值——静默失效最难查；收拢成常量，拼错在编译期就变成「改一处即全改」
private const val KEY_READ_RESULT = "read_result"

object Routes {
    const val LIST = "list"
    const val DETAIL = "detail/{bookId}"
}

// 拼真实路由收拢成函数，理由同清单 11-4：模板串只写一处
fun detailRoute(bookId: String) = "detail/$bookId"

data class Book(val id: String, val title: String)

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络
private val demoBooks = listOf(
    Book("b-001", "Compose 入门"),
    Book("b-002", "布局进阶"),
    Book("b-003", "状态管理"),
)

@Composable
fun ResultPassDemo() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            // 回传通道的收端：详情页写的是「上一个返回栈条目」的 savedStateHandle，
            // 详情页一弹，那个条目正是本页自己——从自己身上读，天然对得上
            val currentEntry = navController.currentBackStackEntry
            val readFlow = currentEntry?.savedStateHandle
                ?.getStateFlow(KEY_READ_RESULT, "")
            // getStateFlow 在从未有人写入时返回带默认值的流：首次进入列表
            // 不会拿到 null；默认空串恰好就是「还没有已读标记」的业务含义
            val readState = if (readFlow != null) {
                // 生命周期感知收集（第 9 章已立名）：界面不可见时自动停止收集
                readFlow.collectAsStateWithLifecycle()
            } else {
                null
            }
            val latestReadId = readState?.value

            // 通道里只存「最近一次标记」：连标两本书时后者会覆盖前者，
            // 所以在本页用已读集合累积，保证每一本标记过的都不丢
            // 列表跳去详情时会离开组合，普通 remember 的集合活不过这一去一回，
            // 故用 rememberSaveable；LaunchedEffect 的完整账目第 10 章记，
            // 这里取「键值变化时执行一次」的最小用法
            var readIds by rememberSaveable { mutableStateOf(setOf<String>()) }
            LaunchedEffect(latestReadId) {
                if (!latestReadId.isNullOrBlank()) {
                    readIds = readIds + latestReadId
                }
            }
            BookListScreen(
                readIds = readIds,
                onOpenDetail = { bookId ->
                    navController.navigate(detailRoute(bookId))
                }
            )
        }
        composable(Routes.DETAIL) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            BookDetailScreen(
                bookId = bookId,
                onMarkRead = { id ->
                    // 回传为什么不走共享可变对象：一个全局单例谁都能随时改、
                    // 改了没人知道、时序上也保证不了列表页回来时恰好读到，
                    // 出了问题无从定位是哪一笔写入——那是暗号式共享；
                    // savedStateHandle 挂在返回栈条目上，数据跟条目同生共死，
                    // 配置变更时还有框架替你保管
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_READ_RESULT, id)
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun BookListScreen(readIds: Set<String>, onOpenDetail: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // key 挂 id（第 7 章立的列表规矩）：列表按身份对号，不按位置硬搬
        items(demoBooks, key = { it.id }) { book ->
            val suffix = if (book.id in readIds) "（已读）" else ""
            Text(
                text = book.title + suffix,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDetail(book.id) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun BookDetailScreen(bookId: String?, onMarkRead: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        // 路由参数是外部输入（同清单 11-4）：取参失败就地兜底，不闪退
        if (bookId.isNullOrBlank()) {
            Text(
                text = "参数缺失，请从列表重新进入",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text(
                text = "图书详情：$bookId",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = { onMarkRead(bookId) }) {
                Text(text = "标记已读")
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ResultPassDemo()
        }
    }
}
// 运行：先按代码清单 11-1/11-2 挂齐依赖并同步工程，再直接运行本文件。
// 预期效果: 启动见三本图书；点任一行进详情，点「标记已读」自动回到列表，该书行尾出现「已读」；再标记另一本，两本书的「已读」标记同时都在。