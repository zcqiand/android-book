import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// InteractionViewModel / InteractionUiState 同清单 9-8；
// EchoState / evaluateEcho 同清单 9-6；CounterCard(count, onIncrement) 同清单 9-2，直接复用。
// UDF 单向数据流在这份代码里成形：状态下行（uiState 一路传进子组件）、
// 事件上行（onXxx 回调一路交回 ViewModel）。界面层零 remember，
// 旋转屏幕时 Activity 与界面重建、ViewModel 原样归还，三项状态全保留
@Composable
fun InteractionScreen(viewModel: InteractionViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        CounterCard(count = uiState.tapCount, onIncrement = viewModel::onTap)
        ToggleRow(isOn = uiState.isSwitchOn, onCheckedChange = viewModel::onSwitchChange)
        EchoPanel(
            echo = uiState.echo,
            inputText = uiState.inputText,
            onInputChange = viewModel::onInputChange
        )
    }
}

@Composable
private fun ToggleRow(isOn: Boolean, onCheckedChange: (Boolean) -> Unit) {
    // Switch 自己不留状态：值由外面给，变化由回调交回去，
    // 与清单 9-2 的 CounterCard 同一条无状态纪律
    Switch(checked = isOn, onCheckedChange = onCheckedChange)
}

@Composable
private fun EchoPanel(
    echo: EchoState,
    inputText: String,
    onInputChange: (String) -> Unit
) {
    // inputText 单独传入：受控输入框要显示用户正在敲的原文，
    // 错误态（Invalid）时原文也不能丢，否则输入框被清空，用户前功尽弃
    Column {
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            label = { Text(text = "输入点什么") },
            isError = echo is EchoState.Invalid,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        // when 不写 else：三分支已穷举密封接口 EchoState，
        // 将来新增形态，编译器会逼着这里同步补分支，漏渲染在编译期就暴露
        val echoText = when (echo) {
            EchoState.Empty -> "还没有输入"
            is EchoState.Echo -> "回显：${echo.text}"
            is EchoState.Invalid -> echo.reason
        }
        // 错误文案用主题错误色上色：颜色跟着语义走，不硬编码色值，
        // 深色模式自动切换到对应的错误色调
        val echoColor = if (echo is EchoState.Invalid) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(
            text = echoText,
            color = echoColor,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InteractionScreen()
        }
    }
}
// 运行：把 setContent { } 里的内容换成 InteractionScreen()。
// 预期效果: 交互页行为与第 8 章同构，回显规则按本章 9.5 交付物口径集中在 evaluateEcho；输入超 20 字出现红色错误文案且原文保留；旋转屏幕后计数、开关、输入三项全部保留。