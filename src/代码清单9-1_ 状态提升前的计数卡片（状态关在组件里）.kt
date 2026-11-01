import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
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

// 状态住在组件肚子里：tapCount 的读与写都被 CounterCard 自己握在手里，
// 谁用这个组件，谁就得接受它的内部状态；外界既读不到也改不了。
// 这是第 8 章交互页的写法，本章从这份代码出发，把状态逐步抬出去
@Composable
fun CounterCard() {
    // remember + mutableStateOf 让计数活过重组；但它的宿主是这个函数自己，
    // 组件销毁重建（例如旋转屏幕）时数值随之清零，这是本写法的先天短板
    var tapCount by remember { mutableStateOf(0) }
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "点了 $tapCount 下", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { tapCount++ }) {
            Text(text = "点一下")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CounterCard()
        }
    }
}
// 运行：把第 4 章模板工程 setContent { } 里的内容换成 CounterCard()。
// 预期效果: 界面显示「点了 0 下」，每点一次按钮数字加一；旋转屏幕后数值归零（本章后续清单解决）。