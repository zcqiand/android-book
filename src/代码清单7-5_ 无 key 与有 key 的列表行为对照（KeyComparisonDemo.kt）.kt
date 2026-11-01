package com.example.keydemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class SeatRow(val id: Int, val passenger: String)

@Composable
fun KeyComparisonDemo(useKey: Boolean) {
    val boardingList = listOf(
        SeatRow(1, "张三"),
        SeatRow(2, "李四"),
        SeatRow(3, "王五")
    )
    var rows by remember { mutableStateOf(boardingList) }
    Column(modifier = Modifier.padding(16.dp)) {
        Button(
            onClick = { rows = rows.drop(1) },
            // 删空后没有可删的行了，禁用按钮比让点击落空更诚实
            enabled = rows.isNotEmpty()
        ) {
            Text(text = "删去第一行")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // 两种挂法唯一差别：带 key 时 Compose 按 id 认行，不带 key 时按列表位置认行
            if (useKey) {
                items(rows, key = { it.id }) { row ->
                    CheckinRow(row = row)
                }
            } else {
                items(rows) { row ->
                    CheckinRow(row = row)
                }
            }
        }
    }
}

@Composable
private fun CheckinRow(row: SeatRow) {
    // 这格点击计数到底属于「这个 id」还是「这个组合位置」，由外层 items 的 key 决定：
    // 带 key 时记忆跟着 id 走，删首行后李四仍记得自己点检过几次；
    // 不带 key 时记忆留在第 0 个位置，数据前移后李四会顶上张三留下的计数
    var tapCount by remember { mutableStateOf(0) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${row.passenger}  点检 $tapCount 次",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { tapCount++ }) {
            Text(text = "点检")
        }
    }
}