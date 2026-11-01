package com.example.themedemo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ThemeTogglingDemo() {
    // 开关状态：读到 true 用暗色。remember/mutableStateOf 的机制第 8 章交底，
    // 本章照抄即可让开关生效。
    var darkThemeOn by remember { mutableStateOf(false) }
    // 颜色一律从 colorScheme 角色取，不写死色值，切换时全界面跟着换肤
    MaterialTheme(
        colorScheme = if (darkThemeOn) darkColorScheme() else lightColorScheme()
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "主题切换演示",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "这行文字引用 onSurface 角色，不写死任何色值",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = { darkThemeOn = !darkThemeOn }) {
                    // DarkMode/LightMode 图标来自 icons-extended 包，
                    // 正是代码清单 7-1/7-2 显式引入的那个依赖
                    Icon(
                        imageVector = if (darkThemeOn) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = null
                    )
                    Text(text = if (darkThemeOn) " 切到亮色" else " 切到暗色")
                }
            }
        }
    }
}