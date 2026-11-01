package com.example.bookshelf

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// 调试入口：人为制造一次崩溃，验证兜底界面；验收完随手拆掉，不进生产
@Composable
fun CrashProbeButton(modifier: Modifier = Modifier) {
    Button(
        onClick = { throw IllegalStateException("人为制造的崩溃：兜底验证") },
        modifier = modifier,
    ) {
        Text("制造一次崩溃")
    }
}
// 运行：把它临时放进书单页顶部后点击。
// 预期效果: 不闪退不白屏，半秒内切到兜底界面，原因行与上面那句文案逐字一致