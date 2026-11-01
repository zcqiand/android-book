package com.example.networkbook

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

// 统一错误模型：网络层出口只认这四种标签，界面层不必再认识任何一个具体异常类
sealed interface ApiError {
    data class Network(val reason: String) : ApiError
    data class Http(val code: Int, val message: String) : ApiError
    data class Parse(val reason: String) : ApiError
    data class Unknown(val reason: String) : ApiError
}

// 映射必须做成 when 穷举：将来新增异常类型，编译器会逼着这里表态，
// 不存在「忘写了一种就漏到界面上」的暗坑
fun mapToApiError(cause: Throwable): ApiError = when (cause) {
    // SerializationException 是 IllegalArgumentException 的子类，必须排在父类分支之前判，
    // 顺序一颠倒，解析失败就会被父类分支截走、贴成错误的标签
    is SerializationException -> ApiError.Parse(cause.message ?: "响应解析失败")
    is HttpException -> ApiError.Http(code = cause.code(), message = cause.message())
    is IOException -> ApiError.Network(cause.message ?: "网络不可用")
    else -> ApiError.Unknown(cause.message ?: "未知错误")
}

// 统一结果模型：Success 与 Failure 二选一，调用面从此与 try-catch 告别
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

// 封装层一次收口：映射与包装只发生在 apiCall 这一个出口，
// 调用面拿到的永远是统一模型，不与具体异常类照面
suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (cause: Throwable) {
        // 取消不是错误而是协程的正常控制流：必须原样放行，
        // 否则结构化并发的取消机制会在这一层被吞掉（详见第 14 章）
        if (cause is CancellationException) throw cause
        ApiResult.Failure(mapToApiError(cause))
    }
// 预期效果: 编译通过即可；错误怎么翻译只此一家，调用方只认 ApiResult 与 ApiError。