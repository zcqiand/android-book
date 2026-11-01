package com.example.navdetaildemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val LIST = "list"
    // {bookId} 是占位符：路由串在这里是「模板」，navigate 时传拼好真实值的串，
    // 框架按模板把值拆回参数；模板串只此一处，改占位符名不会漏改别处
    const val DETAIL = "detail/{bookId}"
}

// 拼真实路由的动作收拢成一个函数：跳转方不再手写模板串，
// 拼错占位符或漏斜杠这类事故从源头被掐断
fun detailRoute(bookId: String) = "detail/$bookId"

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络
private val demoBookIds = listOf("b-001", "b-002", "b-003")

@Composable
fun DetailNavDemo() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            BookListScreen(onOpenDetail = { bookId ->
                navController.navigate(detailRoute(bookId))
            })
        }
        composable(
            route = Routes.DETAIL,
            // arguments 把占位符正式登记成参数并声明类型：
            // 不登记虽然常也能取到，但类型契约不明；登记后取参有名字有类型可对
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            // 路由参数本质是外部输入：跳转方传了什么、框架解析出什么，页面自身担保不了，
            // arguments 这个包也可能整体拿不到（为 null）——所以取参必须做兜底，
            // 不能拿到 null 还直接往下拼文案
            val bookId = backStackEntry.arguments?.getString("bookId")
            BookDetailScreen(bookId = bookId)
        }
    }
}

@Composable
private fun BookListScreen(onOpenDetail: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "图书列表", style = MaterialTheme.typography.headlineMedium)
        demoBookIds.forEach { bookId ->
            Button(onClick = { onOpenDetail(bookId) }) {
                Text(text = "打开 $bookId")
            }
        }
    }
}

@Composable
private fun BookDetailScreen(bookId: String?) {
    // 参数缺失不是崩溃的理由：给一句能指路的提示，比白屏或闪退都体面
    val message = if (bookId.isNullOrBlank()) {
        "参数缺失，请从列表重新进入"
    } else {
        "图书详情：$bookId"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.headlineMedium,
            // 缺参走的是异常路径，用 error 角色把异常态在视觉上也区分出来
            color = if (bookId.isNullOrBlank()) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DetailNavDemo()
        }
    }
}
// 运行：先按代码清单 11-1/11-2 挂齐依赖并同步工程，再直接运行本文件。
// 预期效果: 启动见三本图书按钮；点任一按钮进详情页，分别显示「图书详情：b-001/b-002/b-003」；兜底分支是给参数不可信的路径准备的——取参失败或为空时页面不闪退，显示「参数缺失，请从列表重新进入」。