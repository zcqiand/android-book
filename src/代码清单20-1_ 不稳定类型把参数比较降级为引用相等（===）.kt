package com.example.recompositiondemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 不稳定现场：tags 声明为 List 接口类型，编译器只认接口不认实现，
// BookInfo 整体按不稳定处理，参数比较降级为引用相等（===）。
// strong skipping 默认开启（Kotlin 2.0.20 起）：不稳定不再等于「永不跳过」，
// 本清单 shelf 经 remember 缓存，每轮传入同一批实例，照样被跳过
data class BookInfo(
    val title: String,
    val tags: List<String>
)

@Composable
fun BookRow(book: BookInfo) {
    // 脏数据防御：空串与纯空格标签直接滤掉，不让它们画上界面；
    // 全部被滤空时给「暂无标签」兜底，不留一行空白
    val safeTags = book.tags.filter { it.isNotBlank() }
    Column(modifier = Modifier.padding(8.dp)) {
        Text(text = book.title, style = MaterialTheme.typography.bodyLarge)
        Text(text = if (safeTags.isEmpty()) "暂无标签" else safeTags.joinToString("、"))
    }
}

@Composable
fun RecommenderScreen() {
    var tapCount by remember { mutableStateOf(0) }
    val shelf = remember {
        listOf(
            BookInfo("Compose 入门", listOf("android", "ui")),
            BookInfo("Kotlin 实战", listOf("kotlin")),
            BookInfo("架构拆解", emptyList())
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = "已点击 $tapCount 次")
        shelf.forEach { book -> BookRow(book = book) }
        Button(onClick = { tapCount++ }) {
            Text(text = "点一下")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RecommenderScreen() }
    }
}
// 运行：每点一次按钮，tapCount 变化，RecommenderScreen 函数体重跑一遍；
// 三张推荐行传入的是同一批 BookInfo 实例，引用比较放行，重组计数纹丝不动。
// 想看到「参数没变也重跑」，得让实例每轮换新——清单 20-2 就是这个现场