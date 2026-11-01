package com.example.sideeffectdemo

// HeartbeatBus 同代码清单 10-2，放进同一包即可。
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun LeakyHost() {
    var showTimer by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { showTimer = !showTimer }) {
            Text(text = if (showTimer) "关闭计时页" else "打开计时页")
        }
        // 用开关把页面移出组合来模拟「离开页面」：
        // 不依赖第 11 章才登场的导航，一个 if 就足够制造页面的生死切换
        if (showTimer) {
            TimerScreenLeaky()
        }
    }
}

@Composable
fun TimerScreenLeaky() {
    var isRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableStateOf(10) }
    var heartbeatCount by remember { mutableStateOf(0) }

    // 计时体与清单 10-3 原样一致；完成回调与本清单主题无关，故略去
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
            Log.d("TimerScreenLeaky", "计时任务收尾，剩余 $remainingSeconds 秒")
        }
    }

    // 漏点在这里：把注册搬进了副作用 API，却忘了收尾——
    // LaunchedEffect 的取消只能停掉它自己这个协程任务，
    // 管不了你手工递出去的订阅；页面离开组合时没有任何代码去退订，
    // HeartbeatBus 就一直攥着这份订阅和回调，页面死了订阅还活着
    LaunchedEffect(Unit) {
        HeartbeatBus.subscribe("LeakyTimer") { _ -> heartbeatCount += 1 }
    }

    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "剩余 $remainingSeconds 秒",
            style = MaterialTheme.typography.headlineMedium
        )
        Button(
            onClick = { isRunning = !isRunning },
            enabled = remainingSeconds > 0
        ) {
            Text(text = if (isRunning) "暂停" else "开始")
        }
        TextButton(onClick = { remainingSeconds = 10 }) {
            Text(text = "重置")
        }
        Text(text = "页面在场期间收到心跳 $heartbeatCount 次")
    }
}
// 复现步骤：setContent 换成 LeakyHost()，运行后点「关闭计时页」。
// 预期效果: 程序不崩——这正是泄漏比崩溃更阴的地方；logcat 的 heartbeat tick 行在页面关闭后仍每秒输出，「LeakyTimer 订阅」之后再无退订行，HeartbeatBus 的订阅者个数不回落。