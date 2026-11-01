import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

@Composable
fun BookListScreen() {
    // Compose 里拿 Context 的标准位置；数据库必须挂 applicationContext，防 Activity 泄漏
    val context = LocalContext.current
    val db = AppDb.get(context.applicationContext)

    // 手工装配样板活儿：换数据源、换实现都只动这一处；下一章有专职接手人
    val viewModel: BookListViewModel = viewModel(
        factory = viewModelFactory {
            initializer { BookListViewModel(api = FakeBookApi(), dao = db.bookDao()) }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 进页面即刷新：一次性异步任务住 LaunchedEffect，第 10 章立的老位置；
    // 界面画什么，init 里那条收集链说了算
    LaunchedEffect(Unit) { viewModel.refresh() }

    when (val state = uiState) {
        BookListUiState.Loading -> LoadingPanel()
        is BookListUiState.Content -> Box(modifier = Modifier.fillMaxSize()) {
            BookListPanel(state.books)
            // 教学临时装置：悬浮在列表底部，点一下写一行进库，亲眼看列表自动多一行；验收完即删
            Button(
                onClick = viewModel::insertDemoBook,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text("+1")
            }
        }
        BookListUiState.Empty -> EmptyPanel()
        is BookListUiState.Error -> ErrorPanel(
            reason = state.reason,
            onRetry = viewModel::retry
        )
    }
}
// 注：四个面板私有函数（LoadingPanel/BookListPanel/EmptyPanel/ErrorPanel）沿用清单 12-6
// 原样，不重复给出，其所需 import 保持不变。

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BookListScreen()
        }
    }
}
// 运行：连接设备或启动模拟器，Run 'app'。
// 预期效果: 按下面①到⑤逐发核对现象，全程无白屏无闪退。