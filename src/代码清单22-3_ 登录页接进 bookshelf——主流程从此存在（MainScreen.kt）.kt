package com.example.bookshelf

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
import dagger.hilt.android.AndroidEntryPoint

// 路由集中一个 object（第 11 章立的规矩）：拼错路由串要在运行时才炸，集中定义编译期就现形
object Routes {
    const val LOGIN = "login"
    const val LIST = "list"
}

// 登录页照第 11 章清单 11-6 原样入住 bookshelf：文案一字不改，
// 本章的集成测试逐字断言的就是这三处（「登录」「用户名」「进入列表」）
@Composable
fun LoginScreen(onEnterList: () -> Unit) {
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

// 主流程骨架：startDestination 落在登录页（第 11 章同款），
// LIST 目的地渲染的就是既有三态书单页——数据链一行不动，只给流程加一道门
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onEnterList = {
                    navController.navigate(Routes.LIST) {
                        // 登录页连根弹掉（11.5 老规矩）：进列表后按返回键是退出，不是退回登录
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LIST) {
            BookListScreen()
        }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}
// 运行：Build 工程后运行应用。
// 预期效果: 启动见登录页；点「进入列表」切到书单页，先「加载中」约一秒后三本图书铺开；按返回键退出应用，回不到登录页。