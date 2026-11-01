package com.example.animateitemdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class Task(val id: Int, val title: String, val done: Boolean)

// 演示数据写死只为跑通交互；真实项目里它来自数据库或网络
private val demoTasks = listOf(
    Task(1, "读完第 12 章协程与 Flow", true),
    Task(2, "动手实现清单 13-1", false),
    Task(3, "整理 Compose 动画 API 备忘", false),
    Task(4, "跑通第 11 章导航示例", true),
    Task(5, "预习共享元素转场", false)
)

@Composable
fun AnimateItemDemo() {
    // 列表放进状态里，增删改才会触发重组；nextId 自增保证新任务 id 永不与现存行冲突
    var tasks by remember { mutableStateOf(demoTasks) }
    var nextId by remember { mutableStateOf(6) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = {
                // 追加到末尾而不是插中间：新行的进场动画位置才稳定可预期
                tasks = tasks + Task(nextId, "新任务 $nextId", false)
                nextId++
            }) {
                Text("添加任务")
            }
            OutlinedButton(onClick = {
                tasks = tasks.filterNot { it.done }
            }) {
                Text("删去已完成")
            }
        }

        if (tasks.isEmpty()) {
            // 空态守卫：不写这个分支，删空后列表区整块消失，用户会以为页面挂了
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "全部完成，没有待办",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // key 必须给且必须唯一稳定：Compose 靠它认得“哪一行是谁”，
                // 增删时才能算出哪些行是移动、哪些是真增删，动画才有依据；
                // 用列表下标当 key 是常见反例——删中间一项后所有行错位
                items(tasks, key = { it.id }) { task ->
                    // 完成态换底色也走隐式动画，行被勾掉时有渐变而不是瞬间变色
                    val rowBg by animateColorAsState(
                        targetValue = if (task.done) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.surface,
                        label = "taskBg"
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            // animateItem 替代旧的 animateItemPlacement：增、删、重排三类动画全覆盖
                            .animateItem()
                            .clickable {
                                tasks = tasks.map {
                                    if (it.id == task.id) it.copy(done = !it.done) else it
                                }
                            },
                        shape = RoundedCornerShape(8.dp),
                        color = rowBg
                    ) {
                        Text(
                            text = task.title,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            // 删除线比变色更直白地传达“已完成”，且不依赖颜色（无障碍友好）
                            textDecoration = if (task.done) TextDecoration.LineThrough else null
                        )
                    }
                }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AnimateItemDemo()
            }
        }
    }
}

// 运行：新建 Empty Activity（Compose）工程，把本文件内容覆盖到 MainActivity.kt（包名对齐），直接运行。
// 预期效果: 1. 点「添加任务」，新行在列表末尾淡入出现；2. 点「删去已完成」，被删行淡出、下方行平滑上移归位；
//          3. 点任意行切换完成态，底色渐变、文字加删除线；4. 反复删到空，列表区出现居中提示「全部完成，没有待办」，不白屏。