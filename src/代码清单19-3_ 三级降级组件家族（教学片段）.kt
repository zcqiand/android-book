package com.example.bookshelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// 统一入口：分级标签进，降级界面出；新增分级时编译器逼着这里表态
@Composable
fun GradePanel(
    grade: ErrorGrade,
    detail: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (grade) {
        ErrorGrade.Retryable -> RetryPanel(detail, onRetry, modifier)
        ErrorGrade.Empty -> EmptyPanel(modifier)
        ErrorGrade.Offline -> OfflinePanel(onRetry, modifier)
    }
}

// 可重试：说清发生了什么，递上一枚重试按钮
@Composable
fun RetryPanel(detail: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    DegradeScaffold(
        detail = detail,
        tone = MaterialTheme.colorScheme.error,
        modifier = modifier,
        action = { Button(onClick = onRetry) { Text("重试") } },
    )
}

// 空态：没有错误，只有一句去处
@Composable
fun EmptyPanel(modifier: Modifier = Modifier) {
    DegradeScaffold(
        detail = "书单还是空的，稍后再来看看",
        tone = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

// 无网：先说清处境，再给一条重试的出路（缓存的退路由第 18 章的架构兜着）
@Composable
fun OfflinePanel(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    DegradeScaffold(
        detail = "网络不可用，请检查连接后重试",
        tone = MaterialTheme.colorScheme.error,
        modifier = modifier,
        action = { Button(onClick = onRetry) { Text("再试一次") } },
    )
}

// 三张降级页共用一张骨架：组合优于继承，差异全在参数与插槽里
@Composable
private fun DegradeScaffold(
    detail: String,
    tone: Color,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(detail, style = MaterialTheme.typography.bodyLarge, color = tone)
        action?.invoke()
    }
}
// 运行：把 GradePanel 接进三态页的 Error/Empty 分支（骨架沿用清单 12-6）。
// 预期效果: 三种标签各自渲染出对应的降级页，暗色模式下文案与按钮配色随主题自动切换