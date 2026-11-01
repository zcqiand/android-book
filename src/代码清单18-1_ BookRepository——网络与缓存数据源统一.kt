package com.example.bookshelf

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

// 数据编排层：网络与缓存两个数据源在此收编，对外只暴露领域数据流。
// @Inject 构造器走第 17 章免 @Module 路线（清单 17-6 同款），@Singleton 锁定全程一份
@Singleton
class BookRepository @Inject constructor(
    private val api: BookApi,
    private val dao: BookDao,
) {
    // 读：界面状态由库驱动。observeAll 是 16.3 立的响应式查询，
    // 实体到领域的换算收在边界上，ViewModel 与界面全程不接触 BookEntity
    fun observeBooks(): Flow<List<Book>> =
        dao.observeAll().map { rows -> rows.map(BookEntity::toBook) }

    // 写：网络名单先落库。Success 路径只做 upsertAll 一件事，
    // 界面何时刷新归 16.3 那条「写库即刷」的链，本层不发任何刷新通知；
    // Failure 原样上抛：哪个错误该重试、哪个该降级，是第 19 章的事
    suspend fun refresh(): ApiResult<List<BookDto>> =
        when (val result = apiCall { api.fetchBookList() }) {
            is ApiResult.Success -> {
                dao.upsertAll(result.data.map(BookDto::toEntity))
                result
            }
            is ApiResult.Failure -> result
        }
}

// 网络模型进库，同样在边界换算：author 一并入库；
// 领域模型 Book 暂不消费 author，到边界再取舍
fun BookDto.toEntity(): BookEntity =
    BookEntity(id = id, title = title, author = author)
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过；本清单为数据层，界面接线在 18.5 完成。