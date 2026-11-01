package com.example.expandablecarddemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

// 组件无状态：expanded 与 onToggle 都由调用方传入——这是全书状态提升的惯例。
// 只有组件自己不持有状态，调用方才能实现“单开互斥”“默认全开”这类策略，
// 组件本身则可以在任何页面原样复用
@Composable
fun ExpandableCard(
    question: String,
    answer: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 箭头旋转也走隐式动画：目标值只在 0/180 两个端点间切换，中间帧自动补齐
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevron"
    )
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
                // 旋转挂在 graphicsLayer：绘制层变换，不触发布局重算
                Text(
                    text = "▾",
                    modifier = Modifier.graphicsLayer { rotationZ = rotation }
                )
            }
            // 空答案没有可展开的正文，这个守卫让卡片只剩箭头空转、
            // 不留一段展开后突兀的空白
            if (answer.isNotBlank()) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = answer,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private data class Faq(val id: String, val question: String, val answer: String)

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络。
// 第三条 answer 传空串，专门用来验证空答案守卫
private val demoFaq = listOf(
    Faq("q1", "什么是重组？", "重组指 Compose 重新执行发生变化的可组合函数，用新的计算结果更新界面。"),
    Faq("q2", "隐式动画和显式动画怎么选？", "只改目标值选隐式；需要精确控制时序或多个动画联动时再上显式 API。"),
    Faq("q3", "这条为什么点开没内容？", "")
)

@Composable
fun ExpandableCardDemo() {
    // expandedId 非空即当前展开的那张：互斥逻辑收在调用方，组件保持无状态；
    // 再点同一张置回 null，实现“开着的可以关上”
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        demoFaq.forEach { faq ->
            ExpandableCard(
                question = faq.question,
                answer = faq.answer,
                expanded = expandedId == faq.id,
                onToggle = { expandedId = if (expandedId == faq.id) null else faq.id }
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ExpandableCardDemo()
            }
        }
    }
}

// 运行：新建 Empty Activity（Compose）工程，把本文件内容覆盖到 MainActivity.kt（包名对齐），直接运行。
// 预期效果: 1. 点卡片表头，正文纵向展开并淡入，箭头平滑转半圈；再点一次纵向收起淡出、箭头转回；
//          2. 展开第二张时第一张自动收起，任意时刻至多一张展开；
//          3. 第三张（空答案）点击时只有箭头旋转，卡片高度不变、不留空白。