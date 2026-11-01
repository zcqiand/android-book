package com.example.bookshelf

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// 内存替身：行为对齐清单 16-5 的 BookDao，但零数据库参与，纯 JVM 可跑
class FakeBookDao : BookDao {
    // StateFlow 当表用：写入即重发，正合 16.3 那条「写库即刷」的性子
    private val rows = MutableStateFlow<List<BookEntity>>(emptyList())

    override fun observeAll(): Flow<List<BookEntity>> = rows

    override suspend fun upsertAll(books: List<BookEntity>) {
        // 同 id 覆盖、新 id 追加，最后按 id 排序，对应 @Upsert 与 ORDER BY id
        val merged = rows.value.toMutableList()
        books.forEach { incoming ->
            val index = merged.indexOfFirst { it.id == incoming.id }
            if (index >= 0) merged[index] = incoming else merged.add(incoming)
        }
        rows.value = merged.sortedBy { it.id }
    }

    override suspend fun clearAll() {
        rows.value = emptyList()
    }

    // 测试观察口：替身特有，真实 BookDao 没有这一员
    fun currentRows(): List<BookEntity> = rows.value
}
// 运行：编译通过即可；它住在测试源集里，不进主工程依赖。