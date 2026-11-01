import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// EchoState / evaluateEcho / MAX_ECHO_LENGTH 同清单 9-6：
// 回显形态建模与校验规则原样复用，此处不再重复列出

// 三项状态收进一个不可变数据类，默认值齐全；init 块 require 与 try/catch
// 在这里都不加：四个字段各自类型合法，回显合法性校验已集中在 evaluateEcho
// 一处，重复设防只会制造噪音
data class InteractionUiState(
    val tapCount: Int = 0,
    val isSwitchOn: Boolean = false,
    val inputText: String = "",
    val echo: EchoState = EchoState.Empty,
)

class InteractionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(InteractionUiState())
    val uiState: StateFlow<InteractionUiState> = _uiState.asStateFlow()

    fun onTap() {
        // copy 逐字段替换：状态不可变，每次更新都换新对象，
        // Compose 靠对象替换感知变化，也天然免掉多处引用互踩
        _uiState.value = _uiState.value.copy(tapCount = _uiState.value.tapCount + 1)
    }

    fun onSwitchChange(on: Boolean) {
        _uiState.value = _uiState.value.copy(isSwitchOn = on)
    }

    fun onInputChange(raw: String) {
        // 错误处理位：截断到 60 字符，防止极端超长输入把 uiState 与重组
        // 开销一起撑爆。原文不做 trim：在这里 trim 的话，句尾空格每敲一次
        // 就被吃掉一次，用户打不出带空格的句子；trim 只在展示层做，
        // 规则校验（含 isBlank 判断）仍集中在 evaluateEcho 一处
        val text = raw.take(60)
        _uiState.value = _uiState.value.copy(inputText = text, echo = evaluateEcho(text))
    }
}
// 运行：本清单是纯逻辑层，编译通过即可，界面接线见清单 9-9。
// 预期效果: 三项状态单一出口（uiState），更新入口收敛为 onTap / onSwitchChange / onInputChange 三个事件函数。