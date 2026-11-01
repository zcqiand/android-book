package com.example.legacybook.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BookDetailCard(
    title: String,
    onBorrow: () -> Unit
) {
    // 错误处理位：宿主漏传书名时给兜底标题，照常成页不白屏
    val displayTitle = title.ifBlank { "未命名书目" }
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "这一块由可组合函数描述：配色走 MaterialTheme 角色，不写死色值",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(
                onClick = onBorrow,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(text = "借阅")
            }
        }
    }
}