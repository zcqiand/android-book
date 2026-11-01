package com.example.legacybook

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.example.legacybook.ui.BookDetailCard
import com.example.legacybook.ui.LegacyThemeBridge
import com.example.legacybook.ui.resolveHostDarkMode

class BookDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        val composeCard = findViewById<ComposeView>(R.id.compose_book_card)
        // 统一采用随 ViewTree 生命周期回收的组合策略：AppCompatActivity 装好的
        // ViewTree 生命周期在 Activity 与 Fragment 两种宿主里都在，
        // 一套写法少记一条分支
        composeCard.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeCard.setContent {
            LegacyThemeBridge(darkTheme = resolveHostDarkMode(this)) {
                BookDetailCard(
                    title = intent.getStringExtra("book_title").orEmpty(),
                    // 事件回桥：借阅动作落回 View 世界，弹的是 View 体系的 Toast
                    onBorrow = {
                        Toast.makeText(this, "已加入借阅清单", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}