package com.example.asyncbookpage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// 界面零 remember、零协程：收状态、画界面、上报事件，与第 9 章的无状态纪律同款
@Composable
fun BookListScreen(viewModel: BookListViewModel = viewModel()) {
    // 接线沿用 9.4 的标准管线：只在界面活跃时收集
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // 进页面即加载：一次性异步任务住 LaunchedEffect，第 10 章立的老位置
    LaunchedEffect(Unit) { viewModel.loadBooks() }

    // when 不写 else：四分支已穷举密封接口，将来新增状态，编译器逼着同步补分支
    when (val state = uiState) {
        is BookListUiState.Loading -> LoadingPanel()
        is BookListUiState.Content -> BookListPanel(books = state.books)
        is BookListUiState.Empty -> EmptyPanel()
        is BookListUiState.Error -> ErrorPanel(
            reason = state.reason,
            onRetry = viewModel::retry
        )
    }
}

@Composable
private fun LoadingPanel() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(text = "加载中", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun BookListPanel(books: List<Book>) {
    // 列表老规矩（第 7 章）：items 挂 key，按身份对号
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(books, key = { it.id }) { book ->
            Text(
                text = "${book.id}　${book.title}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun EmptyPanel() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "书架还是空的", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ErrorPanel(reason: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 异常态用主题错误色上色：颜色跟着语义走，不硬编码色值
        Text(
            text = reason,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text(text = "重试")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BookListScreen()
        }
    }
}
// 运行：先按清单 12-1 登记依赖并同步，再直接运行本文件。
// 预期效果: 启动先见「加载中」，约一秒后三本图书铺开；按①到⑤拨动两只开关，空态与错误态各自上屏，重试走回边，无任何一步白屏或闪退。