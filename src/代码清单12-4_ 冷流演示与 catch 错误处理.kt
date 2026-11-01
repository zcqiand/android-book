// 纯 Kotlin 文件：不依赖 Android 与 Compose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking

// failOnPage 是教学用故障开关：传 2 即第 2 页抛异常，传 null 一路顺利
fun fetchPages(failOnPage: Int? = null): Flow<Int> = flow {
    for (page in 1..3) {
        delay(800) // 模拟每页 800 毫秒的弱网延迟
        if (page == failOnPage) {
            throw IllegalStateException("第 $page 页在途中丢了")
        }
        emit(page)
    }
}

fun main() = runBlocking {
    val pageStream = fetchPages(failOnPage = null)
        .onEach { page -> println("[上游] 发出第 $page 页") }
        .map { page -> "第 $page 页（已渲染）" }
        .catch { cause -> println("[兜底] ${cause.message}") }

    println("收集者 A 上场")
    pageStream.collect { line -> println("  A 收到 $line") }
    println("收集者 B 上场")
    pageStream.collect { line -> println("  B 收到 $line") }
}
// 运行：点击 main() 旁的运行箭头。
// 预期效果: A 收集时上游逐页发射，B 上场后「[上游]」日志原样再来一遍，冷流对每位收集者各跑一遍上游；把 failOnPage 改成 2 再跑，异常被 catch 接住打出兜底行，程序不崩。