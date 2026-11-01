package com.example.businesscard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// 选中与未选中两色直接用 Color 常量：主题配色机制第 7 章才讲，这里先不碰 colorScheme
private val TagSelectedColor = Color(0xFF1565C0)
private val TagIdleColor = Color(0xFF9E9E9E)

@Composable
fun ProfileTag(
    text: String,
    // 两个默认值正对应 5.3 的三自问：不关心选中态与点击的调用方，一行都不用多写
    selected: Boolean = false,
    onClick: () -> Unit = {},
) {
    Text(
        text = text,
        color = if (selected) TagSelectedColor else TagIdleColor,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}