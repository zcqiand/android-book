package com.example.stateplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatePlaygroundScreen() {
    // count：它变了→本函数体重跑一遍，未读 count 的子组件被跳过，重组的只有计数文字（跳过粒度第 20 章交底）
    var count by remember { mutableStateOf(0) }
    // switchOn：它变了→同样整页函数体重跑，跳过后真正重组的只有开关与那行会变色的文字
    var switchOn by remember { mutableStateOf(false) }
    // nickname：它变了→未读它的组件被跳过，重组的是输入框与回显行；每敲一个字符都是一次状态写入，
    // 这就是输入框能实时「记得」内容的原因
    var nickname by remember { mutableStateOf("") }

    // 长度判断先算成布尔值再到处用：输入框标错与提示语消费同一份结论，
    // 不会出现「框已标红、提示还没出现」的两张皮
    val isNicknameTooLong = nickname.length > 20

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "状态游乐场",
            style = MaterialTheme.typography.headlineMedium
        )

        // 计数块
        Button(onClick = { count++ }) {
            Text(text = "再点一次")
        }
        Text(text = "已点击 $count 次")

        // 开关块：开关要有可见后果，页面才像「活的」；
        // 这里不真做深色主题，只让一行文字的颜色跟着 switchOn 走
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "深色预览")
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = switchOn,
                onCheckedChange = { switchOn = it }
            )
        }
        Text(
            text = if (switchOn) "深色预览已开启" else "深色预览已关闭",
            // 颜色仍从角色取：开启时切到 primary，关闭时回到正文色，随主题换肤不写死色值
            color = if (switchOn) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        // 文本回显块
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "你的昵称") },
            singleLine = true,
            // isError 让输入框整体切到错误态：边框、指示条变红，
            // 视觉信号由组件代劳，不用自己给边框换颜色
            isError = isNicknameTooLong,
            supportingText = {
                // 提示语带上当前字数，用户不用自己数；
                // 未超长时也保留一行常规引导，行高稳定、出现错误提示时界面不跳动
                Text(
                    text = if (isNicknameTooLong) {
                        "昵称最多 20 字，当前 ${nickname.length} 字"
                    } else {
                        "最多 20 字"
                    }
                )
            }
        )
        Text(
            // 错误处理点一：ifBlank 兜底，空串与纯空格都算「没起名」，
            // 回显退到「世界」，而不是给用户看一句「你好，」的半截话。
            // 超长时选「截断预览」而不是禁止输入：输入框不该在打字中途抢控制权，
            // 让内容先能看，长度问题交给标错与提示语去说
            text = if (isNicknameTooLong) {
                "你好，${nickname.take(20)}（超长，仅预览前 20 字）"
            } else {
                "你好，${nickname.ifBlank { "世界" }}"
            },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
// 运行：把 setContent { } 里的内容换成 StatePlaygroundScreen()。
// 预期效果: 三处交互各自即时生效；昵称超 20 字输入框标错并提示，回显照常（或按你实现给截断态）；清空昵称回显退到「你好，世界」。