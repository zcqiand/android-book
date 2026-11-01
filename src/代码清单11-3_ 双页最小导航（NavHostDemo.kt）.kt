package com.example.navminidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// 目的地路由集中成一个 object：字符串路由若散落在各个点击回调里，
// 拼错一个字母不会有任何编译提示，只会在运行时崩溃；集中定义让拼写错误
// 在编译期就现形，也方便一眼看清这个应用一共有几页
object Routes {
    const val LOGIN = "login"
    const val LIST = "list"
}

@Composable
fun AppNavHost() {
    // rememberNavController：导航控制器要在重组之间活下来，
    // 跳转（navigate）与返回（popBackStack）都听它指挥
    val navController = rememberNavController()
    // NavHost 是目的地注册表：startDestination 声明冷启动落在哪一页
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onEnterList = { navController.navigate(Routes.LIST) })
        }
        composable(Routes.LIST) {
            ListScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun LoginScreen(onEnterList: () -> Unit) {
    // 用 rememberSaveable 而不是 remember：跳去列表页时登录页会离开组合，
    // remember 的值随之销毁，返回后用户名就丢了；saveable 版本能从已保存状态恢复
    var username by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "登录", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(text = "用户名") },
            singleLine = true
        )
        Button(onClick = onEnterList) {
            Text(text = "进入列表")
        }
    }
}

@Composable
private fun ListScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "图书列表页", style = MaterialTheme.typography.headlineMedium)
        // popBackStack 弹出当前页：压在下面的就是登录页，弹完自然落回那里
        Button(onClick = onBack) {
            Text(text = "返回")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavHost()
        }
    }
}
// 运行：先按代码清单 11-1/11-2 挂齐依赖并同步工程，再直接运行本文件。
// 预期效果: 启动落在登录页；点「进入列表」切到列表页，点「返回」回到登录页，输入框里的用户名原样保留。