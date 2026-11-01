package com.example.sideeffectdemo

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// 演示宿主：换档做成两枚按钮而不是下拉框，是为了让副作用 key 的取值变化
// 一按即现——点下去的瞬间就能观察到旧任务作废、新任务重启的全过程
@Composable
fun CountdownHost() {
    var durationSeconds by remember { mutableStateOf(5) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { durationSeconds = 5 }) {
                Text(text = "5 秒档")
            }
            TextButton(onClick = { durationSeconds = 10 }) {
                Text(text = "10 秒档")
            }
        }
        CountdownDemo(totalSeconds = durationSeconds)
    }
}

@Composable
fun CountdownDemo(totalSeconds: Int) {
    // 非法时长在进副作用之前先归一：错误处理前置，
    // 不让调用方给来的坏值钻进框架代管的协程任务里
    val safeTotalSeconds = totalSeconds.coerceIn(1, 3600)
    var remaining by remember { mutableStateOf(safeTotalSeconds) }

    // 副作用 key 的语义：key 是参数不是状态——safeTotalSeconds 一变，
    // 旧的协程任务立刻作废，框架拿新 key 重新起一份；本清单演示的正是这个重启语义
    LaunchedEffect(safeTotalSeconds) {
        // 新任务从新时长起数：重启语义不只是「重跑一遍」，旧任务里数到一半的
        // 剩余值也一并作废，剩余秒数归位到本次的时长
        remaining = safeTotalSeconds
        try {
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
            }
        } finally {
            // finally 是取消、退出、正常结束三者共同的必经之路：
            // 这行日志就是「任务确实停下了」的凭证，换档时上一档必留一行
            Log.d("CountdownDemo", "倒计时任务收尾，剩余 $remaining 秒")
        }
    }

    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "剩余 $remaining 秒",
            style = MaterialTheme.typography.headlineMedium
        )
        Button(
            // onClick 里仍保留大于 0 才减的判断，与 enabled 双保险：
            // 防御边界这件事从来不多做一层
            onClick = { if (remaining > 0) remaining -= 1 },
            // 减到 0 后按钮自动禁用，用户想再点也点不动
            enabled = remaining > 0
        ) {
            Text(text = "手动跳一秒")
        }
        TextButton(onClick = { remaining = safeTotalSeconds }) {
            Text(text = "重置")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CountdownHost()
        }
    }
}
// 运行：点「5 秒档」「10 秒档」两枚换档按钮，盯着剩余秒数和 logcat 里 CountdownDemo 标签的输出。
// 预期效果: 点「10 秒档」后倒计时从 10 重新起数，logcat 先出现上一档的「倒计时任务收尾」行再开始新一档——这就是副作用 key 重启语义的直观证据。