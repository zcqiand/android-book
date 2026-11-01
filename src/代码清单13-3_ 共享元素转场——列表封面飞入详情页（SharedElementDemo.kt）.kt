package com.example.sharedelementdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// 路由模板串只写一处、拼参统一走 detailRoute——第 11 章立的惯例，
// 避免 "detail/$id" 这类模板串散落在多个调用点，改路由名时漏改一处就是运行时崩溃
object Routes {
    const val LIST = "list"
    const val DETAIL = "detail/{bookId}"
}

fun detailRoute(bookId: String) = "detail/$bookId"

data class Book(val id: String, val title: String)

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络
private val demoBooks = listOf(
    Book("b-001", "Compose 入门"),
    Book("b-002", "布局进阶"),
    Book("b-003", "状态管理")
)

// 共享元素 API 当前为实验性，显式声明采纳（编译器要求，也让审阅者一眼看到风险面）
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedElementDemo() {
    val navController = rememberNavController()
    SharedTransitionLayout {
        NavHost(navController = navController, startDestination = Routes.LIST) {
            composable(Routes.LIST) {
                BookListScreen(
                    onOpenDetail = { navController.navigate(detailRoute(it)) },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId")
                BookDetailScreen(
                    bookId = bookId,
                    onBack = { navController.popBackStack() },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun BookListScreen(
    onOpenDetail: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // key 挂 id 是第 7 章立的列表规矩，静态名单也不例外：挂上后行身份稳定，
        // 与共享元素的 key 对号、日后数据动态化都省一层迁移
        itemsIndexed(demoBooks, key = { _, book -> book.id }) { index, book ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDetail(book.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 封面不用图片：48dp 圆角色块就是共享主体，免去图片资源依赖，动画效果不打折；
                // 三个容器色轮换，视觉上仍能区分“不同的书”
                val coverColors = listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.tertiaryContainer
                )
                with(sharedTransitionScope) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .sharedElement(
                                rememberSharedContentState(key = "cover-${book.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                            .background(coverColors[index % coverColors.size], RoundedCornerShape(8.dp))
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun BookDetailScreen(
    bookId: String?,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    // 取参兜底沿用第 11 章的口径：bookId 缺失或不在数据集内时不渲染共享块——
    // 两个页面必须存在同 key 的配对，孤儿共享元素的行为不可预期，宁可降级提示也不赌
    val book = demoBooks.firstOrNull { it.id == bookId }
    if (book == null) {
        Box(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "参数缺失，请从列表重新进入",
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val coverColors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer
    )
    val coverColor = coverColors[demoBooks.indexOf(book) % coverColors.size]

    Column(modifier = Modifier.fillMaxSize()) {
        with(sharedTransitionScope) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .sharedElement(
                        rememberSharedContentState(key = "cover-${book.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                    .background(coverColor, RoundedCornerShape(8.dp))
            )
        }
        Text(
            text = book.title,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.headlineMedium
        )
        Button(
            onClick = onBack,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text("返回")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SharedElementDemo()
            }
        }
    }
}

// 运行：工程需引入 navigation-compose（依赖写法见第 11 章代码清单 11-2），把本文件覆盖到 MainActivity.kt（包名对齐）后直接运行。
// 预期效果: 1. 点列表项，48dp 色块从行内平滑飞到详情页顶部放大成 200dp 高的横幅；
//          2. 点「返回」，色块按原路径飞回列表行原位；3. 不同的书各自配对各自的色块，互不串位；
//          4. 手动构造非法 id（如 detail/bad-id）进详情页，只显示红色兜底提示，不崩溃。