package com.example.recompositiondemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

// BookInfo 与 BookRow 同代码清单 20-1，原样复用（含脏标签过滤兜底），
// 本清单与 20-3 各自补上声明即可编译，此处不再重复列出

@Composable
fun BookshelfScreenBroken() {
    // 病灶一：query 是整页变化最频繁的状态，却读在页面顶层——
    // 每敲一个字符，本函数体整体重跑，与搜索毫无关系的推荐列表被连坐
    var query by remember { mutableStateOf("") }
    // 病灶二：shelf 忘了 remember——每次重组都新建 20 份 BookInfo 实例，
    // 不稳定参数按引用相等（===）比较，引用全换新必判不等，
    // BookRow 集体失去跳过资格；「列表内容看着没变」救不了它，比较的是引用
    val shelf = List(20) { index -> BookInfo("推荐书目 ${index + 1}", listOf("android")) }
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            // 错误处理位：输入截断到 30 字符，防极端长输入把状态与重组开销一起撑爆
            onValueChange = { query = it.take(30) },
            label = { Text(text = "搜索书名") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = "今日推荐（共 ${shelf.size} 本，与搜索词无关）")
        shelf.forEach { book ->
            // 顶层每重跑一轮，每行拿到一份新实例：引用比较必判不等，
            // 全部可见推荐行重执行一遍，Layout Inspector 里计数逐字符累加
            BookRow(book = book)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BookshelfScreenBroken() }
    }
}
// 运行：在搜索框连续敲字，界面照常，但每个字符都拉全页重跑、二十张推荐行集体陪跑——
// 想看清这笔账，先把 Layout Inspector 请出来，20.5 节开工