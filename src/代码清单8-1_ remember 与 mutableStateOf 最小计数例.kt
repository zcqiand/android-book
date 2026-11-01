import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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

@Composable
fun CounterDemo() {
    // 疑问一：重组会把本函数体从头到尾重跑一遍，count 为什么不归零？
    // remember 在组合结构里这个位置开了一格记忆槽：首次执行存入初值 0，
    // 之后每次重组直接取旧值、跳过初始化表达式，count 才有「跨重组存活」的能力；
    // 去掉 remember，每次重组都拿到崭新的 0，按钮就会永远点不动数字。
    // 疑问二：行尾的 by 只是一层语法糖，等价于读写 mutableStateOf 返回对象的
    // .value 属性，机制本身另有交底，此处照抄这个写法即可
    var count by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "已点击 $count 次",
            style = MaterialTheme.typography.headlineMedium
        )
        Button(onClick = { count++ }) {
            // 疑问三：lambda 里只写了一句 count++，没有任何「刷新界面」的代码，
            // 界面凭什么跟着变？count++ 实际是对状态的一次 .value 写入，
            // 写入会通知所有读取它的可组合函数重新执行；Text 读过 count，
            // 于是它所在的范围被重新执行、显示出新值。刷新是状态机制的赠品，无需手工触发
            Text(text = "再点一次")
        }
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
// 运行：本清单自带 MainActivity 脚手架，直接运行 app 即可，无需替换 setContent 内容。
// 预期效果: 连点 N 次，文字即时变为「已点击 N 次」，无闪烁无残留。