package com.example.navcompletedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val LOGIN = "login"
    const val TAB_HOME = "tab_home"
    const val TAB_STATS = "tab_stats"
    const val TAB_MINE = "tab_mine"
    // 首页 tab 承载的就是图书列表页：LIST 必须与 TAB_HOME 同值，
    // 路由注册与底部栏选中态都只认 TAB_HOME 一个源头，别名只为本页语义可读
    const val LIST = TAB_HOME
    // 占位符 {bookId} 同清单 11-4：这里是模板，跳转用 detailRoute(bookId) 拼真值
    const val DETAIL = "detail/{bookId}"
}

// 拼真实路由收拢成函数（同清单 11-4）：模板串只写一处
fun detailRoute(bookId: String) = "detail/$bookId"

// 收发两端共用的通道键（同清单 11-5）：散写的拼错是静默失效，常量化在编译期防
private const val KEY_READ_RESULT = "read_result"

// 底部栏只为 tab 族页面服务：名单收拢一处，显隐判断与日后新增 tab 都只改这里
private val tabRoutes = listOf(Routes.TAB_HOME, Routes.TAB_STATS, Routes.TAB_MINE)

data class Book(val id: String, val title: String)

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络
private val demoBooks = listOf(
    Book("b-001", "Compose 入门"),
    Book("b-002", "布局进阶"),
    Book("b-003", "状态管理"),
)

// 顶层入口：导航控制器在上，Scaffold 管页面骨架（含底部栏），NavHost 管内容区。
// 三级页面（登录/列表/详情）与底部导航全部收进同一张路由图，不再各页各管
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    // 把「当前在哪个目的地」变成可观察状态：底部栏的选中与显隐全吃这份数据，
    // 路由一变界面自动跟上，不需要任何手写刷新代码
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.route

    Scaffold(
        bottomBar = {
            // 底部栏只属于 tab 族页面：登录页还没进「应用」、详情页是压在 tab 上的
            // 二级页，两处出现底部栏都会让页面层级失真，所以按当前路由显隐
            if (currentRoute != null && currentRoute in tabRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.TAB_HOME,
                        onClick = { navController.navigateToTab(Routes.TAB_HOME) },
                        // 本章不引入图标依赖，icon 位传空 lambda 占位即可，
                        // 不影响任何路由行为；图标包的显式依赖话题第 7 章已讲
                        icon = { },
                        label = { Text(text = "首页") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.TAB_STATS,
                        onClick = { navController.navigateToTab(Routes.TAB_STATS) },
                        icon = { },
                        label = { Text(text = "统计") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.TAB_MINE,
                        onClick = { navController.navigateToTab(Routes.TAB_MINE) },
                        icon = { },
                        label = { Text(text = "我的") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            // Scaffold 让出的内容区边界（底部栏的高度）由 innerPadding 带进来，
            // 内容列表不垫这层 padding 会被底部栏压住最后一行
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onEnterList = {
                        navController.navigate(Routes.TAB_HOME) {
                            // 登录页从返回栈里连根弹掉（inclusive 连自己一起算）：
                            // 留着它，用户在首页按系统返回键会退回已完成的登录页，
                            // 登录流程就绕不出来了
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.TAB_HOME) {
                HomeListTab(navController = navController)
            }
            composable(Routes.TAB_STATS) {
                PlaceholderScreen(pageName = "统计")
            }
            composable(Routes.TAB_MINE) {
                PlaceholderScreen(pageName = "我的")
            }
            composable(
                route = Routes.DETAIL,
                // 参数登记与空值兜底同清单 11-4：路由参数是外部输入，取参必须防失败
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId")
                BookDetailScreen(
                    bookId = bookId,
                    onMarkRead = { id ->
                        // 通道约定同清单 11-5：写在上一条目的 savedStateHandle 上，
                        // 不用共享可变对象——谁都能改、时序不可控的暗号式共享靠不住
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(KEY_READ_RESULT, id)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

// tab 切换统一入口：三个选项各堵一种体验毛刺，缺一处都能被用户摸出来
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        // 清栈再落新 tab，并把刚离开的 tab 状态存起来：tab 切换是平行换页，不是层层压栈。
        // 弹回点不能选任何一个 tab 路由：登录页清栈后，栈底随当前 tab 漂移，而 popUpTo 的
        // 目的地不在栈上时 NavController 会静默零弹出，来回切几轮返回栈又堆满旧 tab；
        // 弹到路由图自身（graph.id）永远命中，全部页面级目的地一次弹净，栈上只剩当前 tab
        popUpTo(graph.id) { saveState = true }
        // 目的地已在栈顶就不再压栈：连点同一个 tab 不会叠出好几层相同页面
        launchSingleTop = true
        // 与上面的 saveState 成对使用：切回来时恢复该 tab 上次离开的样子，
        // 而不是每次都从零重新组合
        restoreState = true
    }
}

@Composable
private fun LoginScreen(onEnterList: () -> Unit) {
    // rememberSaveable：页面离开组合再回来时输入不丢（同清单 11-3 的理由）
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
private fun HomeListTab(navController: NavHostController) {
    // 回传通道的收端，约定同清单 11-5：详情页写 previousBackStackEntry，
    // 弹回后那个条目就是本页，从自己身上读天然对得上
    val currentEntry = navController.currentBackStackEntry
    val readFlow = currentEntry?.savedStateHandle
        ?.getStateFlow(KEY_READ_RESULT, "")
    // 生命周期感知收集（第 9 章已立名）：界面不可见时自动停止收集
    val readState = if (readFlow != null) {
        readFlow.collectAsStateWithLifecycle()
    } else {
        null
    }
    val latestReadId = readState?.value

    // 通道只存最近一次标记，已读集合在本页累积，跳详情这一去一回用 saveable 扛住
    var readIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    // LaunchedEffect 的完整账目第 10 章记，这里取「键值变化时执行一次」的最小用法
    LaunchedEffect(latestReadId) {
        if (!latestReadId.isNullOrBlank()) {
            readIds = readIds + latestReadId
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // key 挂 id：第 7 章立的列表规矩，增删时按身份对号，不按位置硬搬
        items(demoBooks, key = { it.id }) { book ->
            val suffix = if (book.id in readIds) "（已读）" else ""
            Text(
                text = book.title + suffix,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate(detailRoute(book.id)) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun BookDetailScreen(bookId: String?, onMarkRead: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        // 路由参数是外部输入（同清单 11-4）：取参失败就地兜底，不闪退
        if (bookId.isNullOrBlank()) {
            Text(
                text = "参数缺失，请从列表重新进入",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text(
                text = "图书详情：$bookId",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = { onMarkRead(bookId) }) {
                Text(text = "标记已读")
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(pageName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 占位目的地只立「路由存在」这件事，页面内容后续章节再填
        Text(text = "$pageName（占位页）", style = MaterialTheme.typography.headlineMedium)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}
// 运行：先按代码清单 11-1/11-2 挂齐依赖并同步工程，再直接运行本文件（等价于 setContent { MainScreen() }）。
// 预期效果: 启动见登录页且无底部栏；点「进入列表」到图书列表，底部出现「首页/统计/我的」三个 tab；点任一行进详情页，底部栏消失；点「标记已读」回到列表，该书行尾出现「已读」；三个 tab 来回切换各自内容不丢、连点同一 tab 不叠页；在列表或详情页按系统返回键都不会退回登录页。