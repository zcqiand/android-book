package com.example.stateplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

// 修复原则：记忆槽的位置要挂在「希望它存活的范围」上。
// 要 signature 跟页面共存亡，就把它的 remember 放在页面层、与 showAdvanced 并列，
// 不放进任何会进出的分支；分支里只负责「该不该渲染输入框」这一件事。
// 与清单 8-3 相比有两处结构差异：signature 的 remember 这两行提到了 if 之前；
// 末尾另加一行签名回显，收起再展开后文字是否还在一眼可验
@Composable
fun AdvancedSignatureFixed() {
    var showAdvanced by remember { mutableStateOf(false) }
    // 修复点：signature 的记忆槽现在挂在页面层的位置上，
    // 分支收起只影响输入框的渲染，槽仍在，值不丢
    var signature by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "高级签名演示")

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "展开高级签名栏")
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = showAdvanced,
                onCheckedChange = { showAdvanced = it }
            )
        }

        if (showAdvanced) {
            // 分支内只渲染：读取页面层的 signature，不再负责它的生死
            OutlinedTextField(
                value = signature,
                onValueChange = { signature = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "个性签名") },
                singleLine = true
            )
        }
        // 回显一行，收起再展开后文字是否还在，一眼可验
        Text(text = "当前签名：${signature.ifBlank { "（未填写）" }}")
    }
}
// 运行：把 setContent { } 里的内容换成 AdvancedSignatureFixed()。
// 预期效果: 重复 8-3 的复现步骤，签名文字在收起再展开后原样保留。