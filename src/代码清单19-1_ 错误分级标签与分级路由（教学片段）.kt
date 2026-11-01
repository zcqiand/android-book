package com.example.bookshelf

// 分级标签：每一级都对应一个用户此刻做得到的动作
sealed interface ErrorGrade {
    data object Retryable : ErrorGrade // 可重试：给一枚重试按钮
    data object Empty : ErrorGrade     // 空态：给一句引导文案
    data object Offline : ErrorGrade   // 无网：给一条检查网络的出路
}

// 分级路由：入口只认第 15 章清单 15-4 的统一错误模型，
// when 对 ApiError 四分支穷举，新增分支时编译器会逼着这里表态
fun resolveGrade(result: ApiResult<List<BookDto>>): ErrorGrade? =
    when (result) {
        is ApiResult.Success ->
            // 空态同样欠用户一个明确去向：请求成功而无数据，不算故障但要有去处
            if (result.data.isEmpty()) ErrorGrade.Empty else null
        is ApiResult.Failure ->
            when (val error = result.error) {
                // 到不了服务器：先按无网对待，缓存的退路在降级组件里给
                is ApiError.Network -> ErrorGrade.Offline
                // 服务端 5xx 与解释不了的失败：重试都是成本最低的第一反应
                is ApiError.Http -> ErrorGrade.Retryable
                is ApiError.Parse -> ErrorGrade.Retryable
                is ApiError.Unknown -> ErrorGrade.Retryable
            }
    }
// 运行：在单元测试里各造一个 ApiResult 喂进来。
// 预期效果: Network 落 Offline，Http/Parse/Unknown 落 Retryable，空列表的 Success 落 Empty，非空 Success 返回 null（界面照常展示数据）