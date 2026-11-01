package com.example.kotlincoroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    // 异常处理器：launch 一类即发即报、无人接住的失败，最后落到这里，避免裸崩
    val handler = CoroutineExceptionHandler { _, throwable ->
        println("作用域兜底接住：${throwable.message}")
    }

    // 对照一：普通 Job 下的 launch，子任务失败沿父链上报，兄弟被连带取消
    val plainScope = CoroutineScope(Job() + handler)
    plainScope.launch {
        delay(50)
        throw IllegalStateException("一号任务失败")
    }
    plainScope.launch {
        try {
            delay(300)
            println("普通作用域二号任务安然无恙")
        } catch (e: CancellationException) {
            println("普通作用域二号任务被连带取消")
            throw e
        }
    }
    delay(400)

    // 对照二：SupervisorJob，失败不上报父级，兄弟互不牵连
    val supervisedScope = CoroutineScope(SupervisorJob() + handler)
    supervisedScope.launch {
        delay(50)
        throw IllegalStateException("一号任务失败")
    }
    supervisedScope.launch {
        delay(300)
        println("监管作用域二号任务安然无恙")
    }
    delay(400)

    // 对照三：async 的失败暂存在 Deferred 里，等到 await 才抛出
    val deferred = supervisedScope.async<Int> {
        delay(50)
        throw IllegalStateException("计算失败")
    }
    try {
        deferred.await()
    } catch (e: IllegalStateException) {
        println("await 处接住：${e.message}")
    }
}
// 运行：直接运行 main。
// 预期效果: 五行输出全部出现：两条「作用域兜底接住：一号任务失败」（两个作用域各结一次账）、「普通作用域二号任务被连带取消」、「监管作用域二号任务安然无恙」、「await 处接住：计算失败」。