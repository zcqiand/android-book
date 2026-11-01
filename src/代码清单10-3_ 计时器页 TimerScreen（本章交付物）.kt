package com.example.sideeffectdemo

// HeartbeatBus 同代码清单 10-2，本章演示工程把两个文件放进同一包即可。
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TimerHost() {
    var totalSeconds by remember { mutableStateOf(10) }
    var finishedCount by remember { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { totalSeconds = 10 }) {
                Text(text = "10 秒档")
            }
            TextButton(onClick = { totalSeconds = 30 }) {
                Text(text = "30 秒档")
            }
        }
        TimerScreen(
            totalSeconds = totalSeconds,
            onCountdownFinished = { finishedCount += 1 }
        )
        Text(text = "已完成 $finishedCount 次专注")
    }
}

@Composable
fun TimerScreen(totalSeconds: Int, onCountdownFinished: () -> Unit) {
    // 非法参数在组合入口就拦：错误暴露在调用现场而不是协程任务里；
    // 档位按钮给的值恒合法，这道栏位防的是将来接入输入框的自由输入
    require(totalSeconds in 1..3600) {
        "专注时长须在 1~3600 秒之间：$totalSeconds"
    }
    var isRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableStateOf(totalSeconds) }
    var heartbeatCount by remember { mutableStateOf(0) }

    // 回调是参数，每轮重组都可能是新函数；长命任务读格子不读旧引用，
    // 走完时喊出去的一定是最新一代回调
    val currentOnFinished by rememberUpdatedState(onCountdownFinished)

    // key = 时长：时长一变旧计时作废、归零待命；两个副作用各管各的 key，互不打架
    LaunchedEffect(totalSeconds) {
        remainingSeconds = totalSeconds
        isRunning = false
    }

    // key = 运行开关：开始即起任务、暂停即收尾，再次开始另起一份新任务；
    // remainingSeconds 经 by 委托拿到的是状态格子的最新值，循环条件不会被
    // 任务启动那一刻的旧值骗到
    LaunchedEffect(isRunning) {
        try {
            while (isRunning && remainingSeconds > 0) {
                delay(1000)
                if (isRunning) remainingSeconds -= 1
            }
            if (isRunning && remainingSeconds == 0) {
                isRunning = false
                currentOnFinished()
            }
        } finally {
            // 收尾日志同时覆盖暂停、换档、离开页面、正常走完四种路径：
            // 任何一种离开方式都逃不过这行凭证
            Log.d("TimerScreen", "计时任务收尾，剩余 $remainingSeconds 秒")
        }
    }

    // 离开即清场老规矩的落地点：进入组合注册、离开组合 onDispose 必退订，
    // 订阅的生死从此与页面的生死对齐
    DisposableEffect(Unit) {
        val subscription = HeartbeatBus.subscribe("TimerScreen") { _ ->
            // 只数本页在场期间收到的心跳：总线 tick 是进程级累计值，
            // 页面计数自己从 0 起加，重进页面即从头累计
            heartbeatCount += 1
        }
        onDispose { subscription.unsubscribe() }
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
            // 走完后再点开始没有意义：减到 0 时按钮一并禁用
            enabled = remainingSeconds > 0
        ) {
            Text(text = if (isRunning) "暂停" else "开始")
        }
        TextButton(onClick = { remainingSeconds = totalSeconds }) {
            Text(text = "重置")
        }
        Text(text = "页面在场期间收到心跳 $heartbeatCount 次")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimerHost()
        }
    }
}
// 运行：点「开始」跑几秒，试试中途「暂停」、「重置」、切「30 秒档」与系统返回键离开。
// 预期效果: 点开始后每秒减一、心跳计数同步增长；切 30 秒档立即重置待命；倒计时走完自动暂停且「已完成」加一；系统返回离开页面后 logcat 出现「TimerScreen 退订」与「心跳总线离线」两行。