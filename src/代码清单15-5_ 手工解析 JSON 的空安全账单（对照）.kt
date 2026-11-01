package com.example.networkbook

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// 与清单 15-6 同一份模型，但手工路线连 @Serializable 都不需要：
// 字段怎么读全凭运行时导航，这正是它与类型安全路线的分野。
// 本清单单独成文件运行，这份复制只服务对照演示，不与类型安全路线共用
data class BookDto(
    val id: String,
    val title: String,
    val author: String = "佚名",
    val rating: Double? = null,
)

// 逐层手工导航：每一步都可能缺、可能类型不对，?. 与 ?: 一路兜到底
fun parseBookManually(jsonText: String): BookDto? = try {
    val root = Json.parseToJsonElement(jsonText).jsonObject
    // 关键字段缺失就整单放弃：返回 null 是这份账单的「解析不出」信号
    val id = root["id"]?.jsonPrimitive?.contentOrNull ?: return null
    val title = root["title"]?.jsonPrimitive?.contentOrNull ?: return null
    // 非关键字段缺了不炸：就地兜底，与清单 15-6 的默认值条款一个意思
    val author = root["author"]?.jsonPrimitive?.contentOrNull ?: "佚名"
    val rating = root["rating"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull()
    BookDto(id = id, title = title, author = author, rating = rating)
} catch (cause: IllegalArgumentException) {
    // 报文畸形与「碰上非原始值」都归到 IllegalArgumentException 名下
    // （SerializationException 是它的子类），这里统一算作「解析不出」
    println("手工解析失败：${cause.message}")
    null
}

fun main() {
    // 缺 rating 的样例：手工路线下每个缺字段都得靠 ?: 单独兜底，一行都省不得
    val jsonText = """{"id": "b-001", "title": "Compose 入门"}"""
    val book = parseBookManually(jsonText)
    if (book == null) {
        println("解析失败，返回了 null")
    } else {
        println("解析成功：id=${book.id} title=${book.title} author=${book.author} rating=${book.rating ?: "无评分"}")
    }
    // 再发一发缺关键字段的坏报文：验证放弃路径真的兜得住
    val broken = parseBookManually("""{"title": "缺 id 的书"}""")
    println("缺 id 报文的解析结果：${broken?.let { it.title } ?: "null（按约定放弃）"}")
}
// 运行：本清单单独成文件，点击 main() 旁的运行箭头（仅需 kotlinx-serialization-json 一件依赖）。
// 预期效果: 先打印「解析成功：id=b-001 title=Compose 入门 author=佚名 rating=无评分」，
// 再打印「缺 id 报文的解析结果：null（按约定放弃）」；全程零 @Serializable 注解参与。