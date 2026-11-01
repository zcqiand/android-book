package com.example.implicitanim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

// 隐式动画的核心思路：只声明“目标值”，中间的过渡帧由 Compose 自动补齐。
// 三个 animateXxxAsState 并排挂在同一个 selected 上——一次点击，缩放、底色、圆角同时过渡，
// 这正是隐式动画相对显式动画的最大优势：不需要手动协调多个动画的时序。
@Composable
fun ImplicitAnimDemo() {
    var selected by remember { mutableStateOf(false) }

    // 为什么不直接把 if 的结果塞进 modifier：直接赋值是逐帧“跳变”，
    // 包一层 AsState 后赋值自动变成“补间过渡”，代码几乎零成本换来动画
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1f,
        label = "cardScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.primaryContainer,
        label = "cardBg"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) 24.dp else 8.dp,
        label = "cardCorner"
    )

    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                // 缩放放在 graphicsLayer（绘制层）而不是改 size：不触发重新测量布局，性能好得多
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clickable { selected = !selected },
            shape = RoundedCornerShape(cornerRadius),
            colors = CardDefaults.cardColors(containerColor = bgColor)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (selected) "已选中" else "点我切换",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (selected) "再点一次复原" else "缩放、底色、圆角会同时变化",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ImplicitAnimDemo()
            }
        }
    }
}

// 运行：新建 Empty Activity（Compose）工程，把本文件内容覆盖到 MainActivity.kt（包名对齐），直接运行。
// 预期效果: 1. 点击卡片，缩放到 1.15 倍、底色从 primaryContainer 过渡到 secondaryContainer、圆角从 8dp 过渡到 24dp，三处同时平滑变化；
//          2. 再点一次，三处同时平滑复原；3. 快速连点时动画始终从当前值继续，不会卡顿或跳帧。