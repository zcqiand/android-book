package com.example.bookshelf

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 第一发：应用一睁眼就装防线，晚一行就有一行的裸崩窗口
        GlobalCrashGuard.install(this)
    }
}
// 运行：直接启动应用。
// 预期效果: 启动行为与改动前完全一致，防线无声就位