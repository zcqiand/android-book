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

// 状态提升后的 CounterCard：内部零 remember，组件只管「长什么样」，
// count 的值与写入权（onIncrement）都交还调用方。替换清单 9-1 的同名函数即可
@Composable
fun CounterCard(count: Int, onIncrement: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "点了 $count 下", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onIncrement) {
            Text(text = "点一下")
        }
    }
}

// 状态提升后总得有人替组件保管状态，这个人就是调用方：CounterDemo 持有两份
// 独立状态，喂给同一个无状态组件，组件因此可以同屏复用任意多份
@Composable
fun CounterDemo() {
    var firstCount by remember { mutableStateOf(0) }
    var secondCount by remember { mutableStateOf(0) }
    Column {
        CounterCard(count = firstCount, onIncrement = { firstCount++ })
        CounterCard(count = secondCount, onIncrement = { secondCount++ })
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CounterDemo()
        }
    }
}
// 运行：把 setContent { } 里的内容换成 CounterDemo()。
// 预期效果: 屏幕出现两张计数卡片，各点各的、互不干扰；状态由 CounterDemo 统一保管，任何一张卡片自己都不存数据。