import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    // 结构化一侧：子任务生在父任务的作用域里，户口挂在父任务名下
    val parent = launch {
        launch {
            try {
                repeat(5) { second ->
                    println("  子任务：第 $second 秒，还在跑")
                    delay(1000)
                }
            } finally {
                // 取消不等于消失：finally 给了任务体面收尾的机会
                println("  子任务：收到取消，收尾退场")
            }
        }
        delay(2500)
        println("父作用域：取消，全体跟随")
        cancel()
    }
    parent.join()

    // 孤儿一侧：GlobalScope 生的任务没有父作用域，取消与异常都管不到它
    GlobalScope.launch {
        repeat(3) { second ->
            delay(1000)
            println("孤儿任务：第 $second 秒，没人管我")
        }
    }
    delay(1500)
    println("main：只等孤儿 1.5 秒就收工")
}
// 运行：点击 main() 旁的运行箭头。
// 预期效果: 子任务跑到第 2 秒后父作用域取消，「收尾退场」行准时出现；孤儿任务至多来得及打印一行，main 收工进程退出，剩下的行永远消失，谁也追不回，这份不可控正是孤儿任务的危险所在。