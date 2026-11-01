// 用 when 模拟一次按用户编号查昵称的请求：查不到时返回 null，
// 让「可能没有值」直接写进返回类型，调用方在编译期就被迫面对它
fun findNickname(userId: Int): String? =
    when (userId) {
        1 -> "小鹿"
        2 -> "阿澈"
        else -> null
    }

fun main() {
    // ?. 安全调用：左边为 null 时整个表达式短路成 null，不再往下求值
    println(findNickname(3)?.length)
    // 先把结果存进 val：智能转换需要稳定的判断对象，函数调用表达式不行
    val nickname = findNickname(1)
    if (nickname != null) {
        // 判空分支里编译器已确认 nickname 非空，直接取长度，无需二次检查
        println(nickname.length)
    }
}