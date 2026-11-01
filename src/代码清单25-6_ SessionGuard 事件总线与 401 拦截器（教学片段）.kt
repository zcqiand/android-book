package com.example.bookshelf

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import okhttp3.Interceptor
import okhttp3.Response

// 会话事件：拦截器与界面层之间唯一的通行证，界面层只认事件、不认响应对象
sealed interface SessionEvent {
    data object Expired : SessionEvent
}

// 会话守卫事件总线：一次性事件走热流，extraBufferCapacity 防瞬时并发丢弃
object SessionGuard {
    private val _events = MutableSharedFlow<SessionEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<SessionEvent> = _events

    // 拦截器侧只经此入口上报：缓冲满时 tryEmit 返回 false，事件按约定放弃
    fun report(event: SessionEvent): Boolean = _events.tryEmit(event)
}

// 401 拦截器：15.3 缝位的另一位正主，只发事件、只交回响应，绝不导航
class UnauthorizedInterceptor(
    private val loginPathSuffix: String = "/login",
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        // 登录端点自身的 401 属于凭据错误，必须豁免：否则输错密码会被守卫
        // 直接弹回登录页，页面上的错误提示永远没机会渲染
        val isLoginRequest = chain.request().url.encodedPath.endsWith(loginPathSuffix)
        if (response.code == 401 && !isLoginRequest) {
            SessionGuard.report(SessionEvent.Expired)
        }
        return response
    }
}
// 预期效果: 编译通过即可；导航动作在清单 25-8 由界面层接手。