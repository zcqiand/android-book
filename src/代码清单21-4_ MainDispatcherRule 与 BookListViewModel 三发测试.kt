package com.example.bookshelf

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestWatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

// 官方模板：测前把 Main 换成测试调度器，测后还原，防止污染同一进程的其他测试
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun buildViewModel(api: FakeBookApi): BookListViewModel =
        BookListViewModel(BookRepository(api, FakeBookDao()))

    @Test
    fun `成功首发名单拨 Content`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = buildViewModel(FakeBookApi())
        advanceUntilIdle() // 虚拟时钟推到没有任务可跑：真实的一秒等待被瞬间跨过
        val state = viewModel.uiState.value
        assertTrue("应拨 Content", state is BookListUiState.Content)
        assertEquals(3, (state as BookListUiState.Content).books.size)
    }

    @Test
    fun `空名单拨 Empty`() = runTest(mainDispatcherRule.testDispatcher) {
        val api = FakeBookApi().apply { returnEmpty = true }
        val viewModel = buildViewModel(api)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is BookListUiState.Empty)
    }

    @Test
    fun `失败且无缓存拨 Error 且可重试`() = runTest(mainDispatcherRule.testDispatcher) {
        val api = FakeBookApi().apply { failOnNext = true }
        val viewModel = buildViewModel(api)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is BookListUiState.Error && state.canRetry)
        assertEquals("网络在途中断了", (state as BookListUiState.Error).reason)
    }
}
// 运行：右键测试类选 Run，三发全绿。
// 预期效果: 无论 FakeBookApi 的 latencyMillis 拧到多大，测试都在毫秒级跑完：
// 等待发生在虚拟时钟里，不发生在现实时间里。