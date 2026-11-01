// 单表达式函数：函数体只有一步求值时，等号后直接写结果，
// 返回类型 String 标在参数表后，连 return 都省了
fun formatProgress(bookTitle: String, pagesRead: Int, totalPages: Int = 300): String =
    "《$bookTitle》已读 $pagesRead/$totalPages 页"

fun main() {
    // totalPages 未传，走默认值 300
    println(formatProgress("Android 开发之旅", pagesRead = 120))
    // 第三项显式传入，覆盖默认值
    println(formatProgress("我的 Kotlin 笔记", pagesRead = 80, totalPages = 200))
}