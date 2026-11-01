package com.example.sideeffectdemo

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

// 进程级单例，模拟一个不随界面生死的外部事件源：
// 真实项目里它对应传感器、广播、推送长连接这类「你不在它也在跳」的心跳
object HeartbeatBus {
    // 用 CopyOnWriteArrayList 是为「一边遍历一边退订」做准备：
    // 遍历期间有人退订不会抛并发修改异常，也不必手动加锁
    private val subscriptions = CopyOnWriteArrayList<Subscription>()
    private val tickCount = AtomicInteger(0)
    private var executor: ScheduledExecutorService? = null

    fun subscribe(tag: String, onTick: (Int) -> Unit): Subscription {
        val subscription = Subscription(tag = tag, onTick = onTick)
        subscriptions.add(subscription)
        Log.d("HeartbeatBus", "$tag 订阅，当前订阅者 ${subscriptions.size} 个")
        ensureRunning()
        return subscription
    }

    private fun ensureRunning() {
        // 已经在跑就直接返回：保证整个进程只有一条心跳线程，
        // 多个页面先后订阅不会叠出成倍的心跳频率
        if (executor != null) return
        // 单线程 + 守护线程：回调顺序有保证，进程退出时也不被它拖住
        executor = Executors.newSingleThreadScheduledExecutor { runnable ->
            Thread(runnable, "heartbeat-bus").apply { isDaemon = true }
        }
        Log.d("HeartbeatBus", "心跳总线上线")
        executor?.scheduleAtFixedRate({ tickOnce() }, 1, 1, TimeUnit.SECONDS)
    }

    private fun tickOnce() {
        val tick = tickCount.incrementAndGet()
        Log.d("HeartbeatBus", "tick $tick，订阅者 ${subscriptions.size} 个")
        for (subscription in subscriptions) {
            subscription.onTick(tick)
        }
    }

    class Subscription internal constructor(
        private val tag: String,
        internal val onTick: (Int) -> Unit
    ) {
        fun unsubscribe() {
            // 重复退订防御：remove 返回 false 说明早已退过，
            // 直接返回，而不是把计数打穿或抛异常
            if (!subscriptions.remove(this)) return
            Log.d("HeartbeatBus", "$tag 退订，剩余订阅者 ${subscriptions.size} 个")
            // 最后一个订阅者走了才关线程并置空：下次有人订阅时能重新上线，
            // 没人订阅时线程也不空转
            if (subscriptions.isEmpty()) {
                executor?.shutdown()
                executor = null
                Log.d("HeartbeatBus", "心跳总线离线")
            }
        }
    }
}

@Composable
fun ThresholdPanel(round: Int, tickThreshold: Int, onThresholdReached: (Int) -> Unit) {
    var tickCount by remember { mutableStateOf(0) }
    // 回调是参数，每轮重组都可能是新函数；rememberUpdatedState 每轮重组
    // 把最新回调写进一个固定的 State 格子，监听器读格子永远读到最新一代回调，
    // 而订阅这份长命任务本身一次都不用重启
    val currentOnThresholdReached by rememberUpdatedState(onThresholdReached)

    DisposableEffect(Unit) {
        // key 传常量：订阅不随轮次重启——重新订阅意味着丢掉已累计的心跳计数，
        // 这正是「哪些东西该随参数重启、哪些不该」的分界线
        val subscription = HeartbeatBus.subscribe("ThresholdPanel") { tick ->
            tickCount = tick
            if (tick == tickThreshold) currentOnThresholdReached(tick)
        }
        // onDispose 是离开组合的必经清场位：页面被移出界面时框架保证调用它，
        // 退订挂在这里，谁也绕不过去
        onDispose { subscription.unsubscribe() }
    }

    Text(text = "第 $round 轮：已收到 $tickCount 次心跳（阈值 $tickThreshold）")
}

@Composable
fun ThresholdDemoHost() {
    var round by remember { mutableStateOf(1) }
    var statusText by remember { mutableStateOf("等待本轮心跳达标") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = statusText)
        ThresholdPanel(
            round = round,
            tickThreshold = 3,
            onThresholdReached = { tick ->
                statusText = "第 $round 轮已在第 $tick 次心跳达标"
            }
        )
        Button(onClick = {
            // 先自增再拼接：round += 1 之后 round 已经是新值，
            // 直接用 $round 拼出来的就是「已进入的第几轮」
            round += 1
            statusText = "已进入第 $round 轮"
        }) {
            Text(text = "进入下一轮")
        }
    }
}
// 预期效果: 约 3 秒后状态行变为「第 1 轮已在第 3 次心跳达标」；点「进入下一轮」后再等 3 秒，状态行报的是新轮次——订阅自始至终没有重启，喊出去的却始终是最新一代回调，这正是 rememberUpdatedState 保住的事。