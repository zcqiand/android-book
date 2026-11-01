package com.example.bookshelf

import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

// 表 15-1 右列的触发法逐一转正：四类失败各一发，断言各自进对分支
class MapToApiErrorTest {

    @Test
    fun `IOException 进 Network 分支`() {
        val error = mapToApiError(IOException("飞行模式"))
        assertTrue("应进 Network 分支", error is ApiError.Network)
    }

    @Test
    fun `HttpException 进 Http 分支并携带状态码`() {
        val response404 = Response.error<BookDto>(404, "not found".toResponseBody(null))
        val error = mapToApiError(HttpException(response404))
        assertTrue(error is ApiError.Http)
        assertEquals(404, (error as ApiError.Http).code)
    }

    @Test
    fun `坏报文进 Parse 分支`() {
        val json = NetworkModule.bookJson
        val cause = try {
            json.decodeFromString<BookDto>("这不是JSON")
            null
        } catch (caught: SerializationException) { caught }
        assertTrue("应抛 SerializationException", cause != null)
        assertTrue(mapToApiError(cause!!) is ApiError.Parse)
    }

    @Test
    fun `意外异常进 Unknown 分支`() {
        val error = mapToApiError(IllegalStateException("炸了"))
        assertTrue(error is ApiError.Unknown)
    }
}
// 运行：右键测试类选 Run，四发各打一条绿勾。
// 预期效果: 4 个测试全部通过；改错任一分支的映射，对应一发当场翻红。