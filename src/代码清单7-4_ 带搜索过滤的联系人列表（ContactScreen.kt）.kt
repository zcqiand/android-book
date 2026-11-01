package com.example.contactlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

// id 用 Long 而非 Int：真实主键往往是数据库自增长整型，宽度口径提前对齐
data class Contact(val id: Long, val name: String, val pinyin: String)

// 演示数据写死在文件里只为跑通交互；真实项目里这份名单来自数据库或网络，
// 数据层接入在第 16 章展开
private val allContacts = listOf(
    Contact(1, "张伟", "zhangwei"),
    Contact(2, "王芳", "wangfang"),
    Contact(3, "李娜", "lina"),
    Contact(4, "刘洋", "liuyang"),
    Contact(5, "陈静", "chenjing"),
    Contact(6, "杨帆", "yangfan"),
    Contact(7, "赵磊", "zhaolei"),
    Contact(8, "黄敏", "huangmin"),
    Contact(9, "周涛", "zhoutao"),
    Contact(10, "吴倩", "wuqian")
)

@Composable
fun ContactScreen() {
    var query by remember { mutableStateOf("") }
    // trim 归一化放最前面做一次，过滤和空态提示共用同一口径，避免首尾空格造成「有结果却不显示」
    val keyword = query.trim()
    val filteredContacts = if (keyword.isBlank()) {
        allContacts
    } else {
        allContacts.filter {
            it.name.contains(keyword, ignoreCase = true) ||
                it.pinyin.startsWith(keyword, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "输入姓名或拼音首字母") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                // 清空按钮只在有输入时出现，空输入时占位反而干扰
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(imageVector = Icons.Filled.Clear, contentDescription = "清空搜索词")
                    }
                }
            },
            singleLine = true
        )
        Text(
            text = "共 ${filteredContacts.size} 位联系人",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
        )
        if (filteredContacts.isEmpty()) {
            // 空结果必须给提示，否则过滤到零条时用户面对一片空白会以为应用卡死
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "没有匹配『$keyword』的联系人",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // key 挂 id：列表增删时 Compose 按 id 对号入座，而不是按位置硬搬
                items(filteredContacts, key = { it.id }) { contact ->
                    ContactRow(contact = contact)
                }
            }
        }
    }
}

@Composable
private fun ContactRow(contact: Contact) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 圆形底取 primaryContainer 角色，字取 onPrimaryContainer，随主题一起换肤
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.first().toString(),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = contact.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = contact.pinyin,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}