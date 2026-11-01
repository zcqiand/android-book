// 纯 Kotlin 文件：不依赖 Android 与 Compose，任何 Kotlin 工程直接可跑。
// 回显规则先于界面定型，是本章重构的第一步：规则能独立测试，界面才有得复用
const val MAX_ECHO_LENGTH = 20

// 密封接口把回显可能处于的形态全部列尽：分支各自带数据（Empty 无数据、
// Echo 带回显文本、Invalid 带原因）。when 收到 EchoState 就必须穷举，
// 漏一个分支编译期直接报错，这正是第 3 章清单 3-2 的同款建模
sealed interface EchoState {
    data object Empty : EchoState
    data class Echo(val text: String) : EchoState
    data class Invalid(val reason: String) : EchoState
}

// 校验集中在这一个纯函数里：输入进、状态出，不碰任何界面代码；
// 规则要改只动这里，界面渲染侧无须跟着改
fun evaluateEcho(raw: String): EchoState = when {
    raw.isBlank() -> EchoState.Empty
    raw.length > MAX_ECHO_LENGTH -> EchoState.Invalid("最多 20 字，当前 ${raw.length} 字")
    else -> EchoState.Echo(raw.trim())
}

fun main() {
    // 三种输入各喂给一个分支：空白、合法、超长
    val samples = listOf("", "Compose 状态管理", "这一行输入远远超过二十个字所以必须命中超长分支被拦下来")
    samples.forEach { raw ->
        println("输入 = \"$raw\"")
        println("结果 = ${evaluateEcho(raw)}")
        println()
    }
}
// 运行：在 Android Studio 打开本文件，点击 main() 旁的运行箭头。
// 预期效果: 控制台依次打印三种输入各命中一个分支的结果（Empty / Echo / Invalid）；删掉 when 中任一分支再编译，立即收到缺分支报错。