package com.example.businesscard

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.businesscard.R

@Composable
fun Avatar(
    // 空串是合法默认值：Coil 加载不了空地址，会走 error 分支，头像体面地落成 fallback 图
    avatarUrl: String = "",
    size: Dp = 72.dp,
) {
    AsyncImage(
        model = avatarUrl,
        contentDescription = "联系人头像",
        modifier = Modifier
            .size(size)
            .clip(CircleShape),
        placeholder = painterResource(R.drawable.avatar_placeholder),
        error = painterResource(R.drawable.avatar_fallback),
        // 网络图宽高比各异，裁满圆形区域才不会在头像框里留白
        contentScale = ContentScale.Crop,
    )
}