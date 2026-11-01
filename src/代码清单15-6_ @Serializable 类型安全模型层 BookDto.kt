package com.example.networkbook

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

// @Serializable 让编译器在编译期生成序列化器：字段怎么读写是声明出来的，
// 不是运行时一层层导航猜出来的——这是与清单 15-5 手工路线的本质区别
@Serializable
data class BookDto(
    val id: String,
    val title: String,
    // 默认值是给缺字段留的活路：报文没给 author，解码照样出对象，只是取「佚名」兜底，
    // 与后端约定的「少给不算错」条款在类型层就兑现
    val author: String = "佚名",
    // Double? 对齐「评分可能不存在」的现实：没有评分与评分为 0 分是两码事，不能混
    val rating: Double? = null,
)

fun main() {
    // 报文里既缺 author 也缺 rating：类型安全路线下这不是事故，是默认值条款的正常生效
    val jsonText = """{"id": "b-001", "title": "Compose 入门"}"""
    // Json 实例的创建有成本，立一次反复用：规矩集中，也让编译器闭嘴
    val json = Json { ignoreUnknownKeys = true }
    try {
        val book = json.decodeFromString<BookDto>(jsonText)
        println("解码成功：id=${book.id} title=${book.title} author=${book.author} rating=${book.rating ?: "无评分"}")
    } catch (cause: SerializationException) {
        // 关键字段缺失不在默认值豁免之列，会在这里被拦下；教学样例给的是完整关键字段
        println("解码意外失败：${cause.message}")
    }
}
// 运行：点击 main() 旁的运行箭头（仅需 kotlinx-serialization-json 与序列化插件）。
// 预期效果: 打印「解码成功：id=b-001 title=Compose 入门 author=佚名 rating=无评分」，
// 缺掉的两个字段分别由默认值与 null 兜住，全程无异常抛出。