package com.example.legacybook.ui

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// 包装器内部正是第 7 章图 7-1 的那次二选一：亮暗两套工厂各备一套，
// 在 MaterialTheme 的 colorScheme 参数上选一套交给全界面
@Composable
fun LegacyThemeBridge(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    ) {
        content()
    }
}

// 读档动作留在 View 世界：AppCompat 的夜间档位里「跟随系统」不等于答案，
// 要替它再问一次系统配置；漏了这支分支，跟随系统档会被永远判成亮色
fun resolveHostDarkMode(context: Context): Boolean {
    return when (AppCompatDelegate.getDefaultNightMode()) {
        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM ->
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        // 弃用注记：MODE_NIGHT_AUTO 已弃用（appcompat 1.1.0 起，官方建议改用
        // FOLLOW_SYSTEM）；老工程若仍设 AUTO，会落进这支恒判亮色，
        // 请并入 FOLLOW_SYSTEM 分支一起查系统配置
        else -> AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
    }
}