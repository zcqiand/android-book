import android.os.Bundle
import android.util.Log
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 状态链路换成 StateFlow 标准接线：
// MutableStateFlow 私有，写入权只留给 ViewModel 自己；对外暴露的是
// asStateFlow() 出来的只读视图，类型从 MutableStateFlow 收窄成 StateFlow，
// 调用方拿不到给 .value 赋值的通道，写入权被类型系统挡住
class TapViewModel : ViewModel() {
    private val _tapCount = MutableStateFlow(0)
    val tapCount: StateFlow<Int> = _tapCount.asStateFlow()

    fun increment() {
        _tapCount.value += 1
    }

    override fun onCleared() {
        Log.d("TapViewModel", "onCleared")
    }
}

@Composable
fun TapScreen() {
    val viewModel: TapViewModel = viewModel()
    // collectAsStateWithLifecycle 全名即语义：仅在界面活跃时收集流并转成
    // Compose State，退到后台自动停止收集，不给看不见的界面白做更新；
    // 比 9-4 直接读 var 多一层保障：状态来源与组件生命周期正式解耦
    val tapCount by viewModel.tapCount.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "点了 $tapCount 下",
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = { viewModel.increment() }) {
            Text(text = "点一下")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TapScreen()
        }
    }
}
// 运行：把 setContent { } 里的内容换成 TapScreen()（依赖登记同清单 9-3）。
// 预期效果: 行为与清单 9-4 一致（点击自增、旋转保留、退出见 onCleared），但状态链路已换成 StateFlow 到 Compose State 的标准接线。