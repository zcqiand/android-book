package com.example.bookshelf

import okhttp3.Interceptor
import okhttp3.Response

// 令牌内存持有：进程内即时生效；落盘的加密存储是第 26 章的正主
object TokenHolder {
    @Volatile var accessToken: String? = null
}

// token 注入拦截器：15.3 缝位的正主之一，请求出门前统一盖章
class AuthTokenInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = TokenHolder.accessToken
        val request = if (token.isNullOrBlank()) {
            // 无令牌原样放行：登录这类请求本身就不能带 Authorization 头
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        // proceed 是放行闸门：盖章后的请求交还链路，注入对调用面不可见
        return chain.proceed(request)
    }
}
// 预期效果: 编译通过即可；注入是否真的发生，25.5 节第②发用日志实证。