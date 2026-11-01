// 输入可能缺失也可能不是数字，?. 安全调用链把两次判空串起来，
// ?: 空合并给一路兜底默认值 0，适合「缺了就按 0 页算」的宽松场景
fun parsePages(raw: String?): Int =
    raw?.trim()?.toIntOrNull() ?: 0

// ?: 右侧接 throw 是错误处理惯用法：宽松场景给默认值，
// 严格场景把「输入非法」当异常抛出去，处置权交给调用方
fun requirePages(raw: String?): Int =
    raw?.toIntOrNull() ?: throw IllegalArgumentException("页数缺失或不是整数")

fun main() {
    // 默认值一路：三个输入各归各的落点，程序不受影响
    println(parsePages(" 96 "))
    println(parsePages(null))
    println(parsePages("abc"))
    // 严格一路：合法输入直接放行
    println(requirePages("120"))
    // throw 那路用 try-catch 接住，打印异常消息，保证 main 完整跑完不崩溃
    try {
        println(requirePages(null))
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
}