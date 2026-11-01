package com.example.bookshelf

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ApiCallCancellationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `取消不进 Failure 原样放行`() = runTest(mainDispatcherRule.testDispatcher) {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            apiCall<BookDto> { delay(Long.MAX_VALUE) }
        }
        deferred.cancel() // 模拟 12.3 的父取消：任务在挂起点被掐断
        val outcome = runCatching { deferred.await() }
        // 守约形态：抛出的是 CancellationException 本尊；
        // 若 apiCall 错把它包成 Failure，这一发当场翻红
        assertTrue(outcome.exceptionOrNull() is CancellationException)
    }
}
// 运行：右键测试类选 Run。
// 预期效果: 测试通过；把清单 15-4 里放行 CancellationException 那行注释掉再跑，
// apiCall 会把取消包成 Failure，本发当场翻红，守约生效。