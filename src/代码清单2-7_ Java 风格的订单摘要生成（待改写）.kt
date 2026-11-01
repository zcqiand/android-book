fun orderStatus(code: Int): String? =
    when (code) {
        1 -> "待付款"
        2 -> "已付款"
        3 -> "已发货"
        // 查不到对应状态码，用 null 表示「无此状态」
        else -> null
    }

fun buildOrderSummary(code: Int, buyerNickname: String?): String {
    val status = orderStatus(code)
    // 残留一：显式 if-null 判空分支，四行手工兜底
    val nickname: String
    if (buyerNickname == null) {
        nickname = "游客"
    } else {
        nickname = buyerNickname
    }
    // 残留二：!! 非空断言，把空检查从编译期推迟到运行时
    val safeStatus = status!!
    // 残留三：字符串用 "+" 拼接
    return "订单状态：" + safeStatus + "，买家：" + nickname
}

fun main() {
    // 正常路径：状态码能查到，昵称非空
    println(buildOrderSummary(2, "小鹿"))
    // 故意失败演示：状态码 99 查不到，status 为 null，
    // status!! 在运行时抛出 NullPointerException，程序中止
    println(buildOrderSummary(99, null))
}