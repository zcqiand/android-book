package com.example.recompositiondemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

// 修复二：@Immutable 是向编译器签下的契约。shelf 建成后从不改动，契约成立；
// 注解把比较从引用升级为内容（equals）：将来状态层若用 copy 产出内容相等
// 的新实例（第 9 章 InteractionUiState 的更新模式），依然放行不重执行。
// 若哪天换成可变列表再原地改值，界面会静默不更新，契约违约的代价前面交代过
@Immutable
data class BookInfo(
    val title: String,
    val tags: List<String>
)

@Composable
fun BookRow(book: BookInfo) {
    // 同代码清单 20-1：脏标签过滤加空标签兜底，原样保留
    val safeTags = book.tags.filter { it.isNotBlank() }
    Column(modifier = Modifier.padding(8.dp)) {
        Text(text = book.title, style = MaterialTheme.typography.bodyLarge)
        Text(text = if (safeTags.isEmpty()) "暂无标签" else safeTags.joinToString("、"))
    }
}

@Composable
fun BookshelfScreenFixed() {
    // 修复一：shelf 提回 remember——同一份实例每轮复用，
    // 不稳定参数按引用相等比较，同一实例照样放行，连坐消失
    val query = remember { mutableStateOf("") }
    val shelf = remember {
        List(20) { index -> BookInfo("推荐书目 ${index + 1}", listOf("android")) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(
            queryState = query,
            // 修复三配套：这份 lambda 只捕获 query（MutableState 是稳定类型），
            // 捕获值不变则字面量被自动记忆化，不会拖垮子组件的跳过判定；
            // 截断到 30 字符的错误处理位与清单 20-2 同款
            onQueryChange = { query.value = it.take(30) }
        )
        Text(text = "今日推荐（共 ${shelf.size} 本，与搜索词无关）")
        shelf.forEach { book -> BookRow(book = book) }
    }
}

@Composable
private fun SearchField(
    queryState: State<String>,
    onQueryChange: (String) -> Unit
) {
    // 修复三：读取发生在这里——query 变化只重组本函数范围，列表不再连坐；
    // 写入口仍收在页面层一个位置，第 9 章立的写入权纪律不受影响
    val query by queryState
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(text = "搜索书名") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BookshelfScreenFixed() }
    }
}
// 运行：界面长相与行为同清单 20-2 完全一致，变化全在重组范围