fun orderStatus(code: Int): String? =
    when (code) {
        1 -> "待付款"
        2 -> "已付款"
        3 -> "已发货"
        else -> null
    }

fun buildOrderSummary(code: Int, buyerNickname: String?): String {
    // 改写点①②：?: 空合并一行收拢判空与兜底，
    // 左侧为 null 时取右侧的默认值，类型保持非空 String
    val nickname = buyerNickname ?: "游客"
    // 改写点①：null 在编译期就被要求给出去处，占位文案顶替崩溃
    val status = orderStatus(code) ?: "未知状态"
    // 改写点③：字符串模板替换 "+" 拼接
    return "订单状态：$status，买家：$nickname"
}

fun main() {
    println(buildOrderSummary(2, "小鹿"))
    println(buildOrderSummary(99, null))
}