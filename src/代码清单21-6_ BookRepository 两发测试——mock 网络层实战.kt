package com.example.bookshelf

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookRepositoryTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `refresh 成功名单先落库`() = runTest(mainDispatcherRule.testDispatcher) {
        val dao = FakeBookDao()
        val repository = BookRepository(FakeBookApi(), dao)
        val result = repository.refresh()
        advanceUntilIdle()
        assertTrue(result is ApiResult.Success)
        // 落库证据：三行进表；边界换算连 author 一并入库（清单 18-1 的承诺）
        assertEquals(3, dao.currentRows().size)
        assertEquals("Compose 入门", dao.currentRows().first().title)
    }

    @Test
    fun `refresh 失败上抛 Failure 且库不脏写`() = runTest(mainDispatcherRule.testDispatcher) {
        val dao = FakeBookDao()
        val api = FakeBookApi().apply { failOnNext = true }
        val repository = BookRepository(api, dao)
        val result = repository.refresh()
        advanceUntilIdle()
        assertTrue(result is ApiResult.Failure)
        assertTrue((result as ApiResult.Failure).error is ApiError.Unknown)
        assertEquals(0, dao.currentRows().size)
    }
}
// 运行：右键测试类选 Run，两发全绿。
// 预期效果: 成功一发见三行进表，失败一发见 Failure 且替身表保持空：
// Repository 只做编排、错误原样上抛的分工，从此各有一发测试守着。