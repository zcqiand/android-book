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

// 病灶在下方 if 分支里：signature 的 remember 写在了条件分支内部。
// 为什么编译器不报错？因为这是完全合法的 Kotlin：remember 只是个普通函数调用，
// 放在 if 里调用没有任何语法问题；运行时也不崩溃，一切按机制正常运转。
// 那文字为什么会归零？可组合函数没有持久对象，remember 的记忆槽按
// 「组合结构中的位置」存放：分支不执行时，那个位置根本不存在，槽随之被丢弃；
// 再展开时，该位置重新出现，框架建一个新槽、存入新的初值空串。
// 机制每一步都没错，症状却像「应用失忆」，这正是本清单要让你亲眼看到的东西
@Composable
fun AdvancedSignatureBroken() {
    // showAdvanced 放在页面层：它决定分支走不走，自身必须在分支之外才有资格活过重组
    var showAdvanced by remember { mutableStateOf(false) }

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
            // 错误写法现场：signature 的 remember 挂在了 if 分支里的位置上，
            // 分支一收起，这个位置连同记忆槽一起消失，输入过的文字无处安放
            var signature by remember { mutableStateOf("") }
            OutlinedTextField(
                value = signature,
                onValueChange = { signature = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "个性签名") },
                singleLine = true
            )
        }
    }
}
// 复现步骤：运行→展开签名栏→输入任意文字→收起→再展开。
// 预期效果: 无报错无崩溃，已输入的签名文字归零，输入框回到空串初值。