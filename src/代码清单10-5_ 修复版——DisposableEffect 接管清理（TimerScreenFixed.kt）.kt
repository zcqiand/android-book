package com.example.sideeffectdemo

// 修复版与清单 10-4 的关键差别在订阅块：从 LaunchedEffect 换成 DisposableEffect，
// 退订收进 onDispose——订阅的生死从此与页面对齐。
// HeartbeatBus 同代码清单 10-2，放进同一包即可。
import android.util.Log
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

@Composable
fun TimerScreenFixed() {
    // 状态与计时同代码清单 10-4 的 TimerScreenLeaky；UI 为省篇幅精简成一行文字，
    // 动手时照抄 10-4 的完整界面即可
    var isRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableStateOf(10) }
    var heartbeatCount by remember { mutableStateOf(0) }

    LaunchedEffect(isRunning) {
        try {
            while (isRunning && remainingSeconds > 0) {
                delay(1000)
                if (isRunning) remainingSeconds -= 1
            }
            if (isRunning && remainingSeconds == 0) {
                isRunning = false
            }
        } finally {
            Log.d("TimerScreenFixed", "计时任务收尾，剩余 $remainingSeconds 秒")
        }
    }

    // 关键差别就在这个块：注册与退订收进同一个 DisposableEffect，
    // onDispose 由框架在离开组合时保证调用，想漏都漏不掉
    DisposableEffect(Unit) {
        val subscription = HeartbeatBus.subscribe("FixedTimer") { _ ->
            heartbeatCount += 1
        }
        onDispose { subscription.unsubscribe() }
    }

    Text(text = "剩余 $remainingSeconds 秒，已收到心跳 $heartbeatCount 次")
}
// 复现步骤：LeakyHost 里的 TimerScreenLeaky() 换成 TimerScreenFixed() 再运行。
// 预期效果: 点「关闭计时页」后 logcat 立刻出现「FixedTimer 退订」行，tick 行随之停止，订阅者个数回落为 0——离开即清场，老规矩兑现。