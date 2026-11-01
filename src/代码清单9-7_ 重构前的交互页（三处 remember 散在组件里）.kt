import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 重构前对照组：与第 8 章 8.4 的交互页同构（回显规则按本章 9.5 交付物口径）。三个问题摆在一起看：
// 状态散落在组件里，谁也管不着谁；
// 回显规则（isBlank 与长度判断）直接埋在界面代码里，改规则就得动界面；
// 状态宿主是组件本身，旋转屏幕后三项全部归零。
// 本章后面两节把这三件事逐一收拢
@Composable
fun InteractionScreenLegacy() {
    var tapCount by remember { mutableStateOf(0) }
    var isSwitchOn by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = { tapCount++ }) {
            Text(text = "点了 $tapCount 下")
        }
        Switch(checked = isSwitchOn, onCheckedChange = { isSwitchOn = it })
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text(text = "输入点什么") }
        )
        // 回显逻辑长在界面里：手写 if-else 分支，漏一个形态也不会有编译器提醒
        val echoText = if (inputText.isBlank()) {
            "还没有输入"
        } else if (inputText.length > 20) {
            "最多 20 字，当前 ${inputText.length} 字"
        } else {
            "回显：${inputText.trim()}"
        }
        Text(text = echoText)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InteractionScreenLegacy()
        }
    }
}
// 运行：把 setContent { } 里的内容换成 InteractionScreenLegacy()。
// 预期效果: 三个控件功能可用，但回显规则埋在界面里；旋转屏幕后计数、开关、输入三项全部归零。