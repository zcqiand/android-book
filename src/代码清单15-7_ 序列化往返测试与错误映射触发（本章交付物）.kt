package com.example.networkbook

import java.io.IOException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// 本章交付物：全离线验收，与清单 15-2 至 15-4、15-6 同包放置后即可运行
fun main() {
    // 复用清单 15-2 的那把 Json：全局一套「忽略未知字段」的规矩，不另起炉灶
    val json = NetworkModule.bookJson
    var passed = 0
    var failed = 0

    fun check(name: String, condition: Boolean) {
        if (condition) {
            passed++
            println("[通过] $name")
        } else {
            failed++
            println("[失败] $name")
        }
    }

    // ① 往返一致：编码再解码，回来的必须与原对象等价
    val original = BookDto(id = "b-001", title = "Compose 入门", author = "佚名", rating = 4.5)
    val roundTrip = json.decodeFromString<BookDto>(json.encodeToString(original))
    check("往返一致", roundTrip == original)

    // ② 缺字段走默认值：报文只给 id 与 title，author 与 rating 各走各的兜底
    val sparse = json.decodeFromString<BookDto>("""{"id": "b-002", "title": "布局进阶"}""")
    check("缺字段走默认值", sparse.author == "佚名" && sparse.rating == null)

    // ③ 类型不匹配故意失败：id 给成数字，解析必须在门口拦下并给出人话
    val typeMismatchCaught = try {
        json.decodeFromString<BookDto>("""{"id": 123, "title": "类型不匹配"}""")
        false
    } catch (cause: SerializationException) {
        println("  拦截信息：${cause.message}")
        true
    }
    check("类型不匹配触发 SerializationException", typeMismatchCaught)

    // ④ 错误映射四分支逐一人为触发：网络、HTTP、解析、未知各来一发
    check("IOException 映射为 Network", mapToApiError(IOException("飞行模式")) is ApiError.Network)

    // 线上 HttpException 由挂起调用收到错误码时自动抛出；离线演示先造一枚 404 响应，
    // 再把它喂给 HttpException 当原料（Response.error 只造响应、不抛异常）
    val response404 = Response.error<BookDto>(404, "not found".toResponseBody(null))
    val httpError = mapToApiError(HttpException(response404))
    check(
        "HttpException 映射为 Http 且 code=404",
        httpError is ApiError.Http && httpError.code == 404
    )

    val parseError = try {
        json.decodeFromString<BookDto>("这不是JSON")
        null
    } catch (cause: SerializationException) {
        mapToApiError(cause)
    }
    check("坏报文映射为 Parse", parseError is ApiError.Parse)

    check(
        "IllegalStateException 映射为 Unknown",
        mapToApiError(IllegalStateException("炸了")) is ApiError.Unknown
    )

    // ⑤ apiCall 正反两发：成功包 Success，块内抛网络错得 Failure；
    // apiCall 是挂起函数，演示里用 runBlocking 提供协程上下文（Android 上另有正位，见第 12 章）
    val okResult = runBlocking { apiCall { "同步返回" } }
    check("apiCall 成功包 Success", okResult is ApiResult.Success && okResult.data == "同步返回")
    val failResult = runBlocking { apiCall<String> { throw IOException("飞行模式") } }
    check(
        "apiCall 失败得 Failure",
        failResult is ApiResult.Failure && failResult.error is ApiError.Network
    )

    println("------")
    println("汇总：$passed 通过 / $failed 失败，共 ${passed + failed} 发")
    if (failed == 0) println("往返测试跑通")
}
// 运行：与清单 15-2 至 15-4、15-6 同包贴入后，点击 main() 旁的运行箭头（全程不发起真实网络请求）。
// 预期效果: 九发全部打印 [通过]，③ 附带一行「拦截信息：…」的人话报错，
// 末三行为「汇总：9 通过 / 0 失败，共 9 发」与「往返测试跑通」。