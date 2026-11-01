fun main() {
    // 书名和总页数一经确定就不该被改，用 val 让编译器守住这一点
    val bookTitle = "Android 开发之旅"   // 类型推断为 String
    val totalPages = 320                 // 类型推断为 Int
    // 阅读进度会随阅读推进，需要重新赋值，所以用 var
    var pagesRead = 128

    pagesRead += 42                      // 今天又读了 42 页

    // 字符串模板：$变量名 直接嵌入字符串，输出前自动转成文本
    println("《$bookTitle》共 $totalPages 页，已读 $pagesRead 页")
}