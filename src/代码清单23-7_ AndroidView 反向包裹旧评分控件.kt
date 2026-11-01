package com.example.legacybook.ui

import android.widget.RatingBar
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun LegacyRatingSection(
    rating: Double,
    onRatingChange: (Double) -> Unit
) {
    // 防线三：越界评分（负数、超五星）压回合法区间再上屏
    val safeRating = rating.coerceIn(0.0, 5.0)
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = "读者评分：$safeRating 分",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        AndroidView(
            modifier = Modifier.padding(top = 8.dp),
            // factory 只在首次组合时执行一次：把旧控件造出来、调好外观、挂好监听。
            // fromUser 过滤（防线一）：程序化赋值也会触发监听，只有用户真拨动才出桥
            factory = { context ->
                RatingBar(context).apply {
                    numStars = 5
                    stepSize = 0.5f
                    onRatingBarChangeListener = { _, value, fromUser ->
                        if (fromUser) onRatingChange(value.toDouble())
                    }
                }
            },
            // update 在布局填充后先执行一次初次同步，此后参数变化引发重组时再执行：
            // 只把 Compose 状态同步进 View。
            // 相等检查（防线二）：值没变不重复赋值。
            // 死循环禁令：这里严禁回写 Compose 状态——写入触发重组、
            // 重组再触发 update，两边互相惊动，界面当场卡死
            update = { bar ->
                val target = safeRating.toFloat()
                if (bar.rating != target) bar.rating = target
            }
        )
    }
}