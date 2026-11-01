package com.example.businesscard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// 第一块：名片本体。头像、三段文字、标签行全部收在 Column 里，bio 中的 \n 会被 Text 直接换成换行
@Composable
fun BusinessCard(
    name: String,
    title: String,
    bio: String,
    avatarUrl: String = "",
    tags: List<String> = emptyList(),
) {
    Column {
        Avatar(avatarUrl = avatarUrl)
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            text = bio,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        // 标签行：Row 的排布规则下一章正式讲，这里只取最简形态
        Row(modifier = Modifier.padding(top = 12.dp)) {
            tags.forEach { tag ->
                ProfileTag(text = tag)
            }
        }
    }
}

// 第二块：屏幕壳子，垫一层边距装一张名片。直链先空着跑通骨架，真实图片留到验收第③项
@Composable
fun BusinessCardScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        BusinessCard(
            name = "沈知远",
            title = "Android 开发工程师",
            bio = "五年 Android 开发经验\n正在把 Compose 逐个组件拆开重学",
        )
    }
}

// 第三块：入口。MaterialTheme 是模板自带主题，包一层让文字样式取自当前主题
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BusinessCardScreen()
            }
        }
    }
}

// 第四块：预览。传完整参数但省略 avatarUrl，走默认值，Preview 面板不启模拟器也能看效果
@Preview(showBackground = true)
@Composable
fun BusinessCardPreview() {
    MaterialTheme {
        BusinessCard(
            name = "沈知远",
            title = "Android 开发工程师",
            bio = "五年 Android 开发经验\n正在把 Compose 逐个组件拆开重学",
            tags = listOf("Compose", "Kotlin", "开源"),
        )
    }
}