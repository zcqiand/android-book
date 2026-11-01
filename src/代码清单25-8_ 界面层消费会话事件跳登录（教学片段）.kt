package com.example.bookshelf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController

// 组合进入即开始收集：事件到达才跳转，平时零开销
@Composable
fun SessionGuardEffect(navController: NavHostController) {
    LaunchedEffect(Unit) {
        SessionGuard.events.collect { event ->
            when (event) {
                SessionEvent.Expired -> navController.navigate(Routes.LOGIN) {
                    // popUpTo 弹到起始目的地并 inclusive：过期会话不留任何可以后退回去的页面
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
        }
    }
}
// 预期效果: 令牌失效触发 401 后，界面自动切回登录页，按系统返回键无法退回原页面。