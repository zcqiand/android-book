// 纯 Kotlin 文件：不依赖 Android 与 Compose，任何带协程依赖的 Kotlin 工程直接可跑
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

data class Book(val id: String, val title: String)

// suspend 是这道题的全部魔法：函数体里可以放心地 delay（等网络），
// 看上去是顺序执行，实际等待期间线程早已让出去干别的活
suspend fun fetchBookList(): List<Book> {
    delay(1000) // 模拟弱网：请求在途一秒
    return listOf(
        Book("b-001", "Compose 入门"),
        Book("b-002", "布局进阶"),
        Book("b-003", "状态管理"),
    )
}

fun main() = runBlocking {
    // runBlocking 只活在演示与测试里：它把调用线程堵到块内代码跑完为止，
    // Android 主线程禁用；界面世界的起法 12.5 给出
    println("开始加载")
    val books = fetchBookList()
    books.forEach { book -> println("${book.id} ${book.title}") }
    println("加载完成，共 ${books.size} 本")
}
// 运行：点击 main() 旁的运行箭头。
// 预期效果: 先打印「开始加载」，约一秒后依次列出三本图书，末行是「加载完成，共 3 本」；等待的那一秒里没有任何线程干等，这正是挂起与阻塞的分野。