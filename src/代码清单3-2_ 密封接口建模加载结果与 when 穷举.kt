sealed interface LoadResult {
    data class Success(val items: List<String>) : LoadResult
    data class Failure(val message: String) : LoadResult
    object Loading : LoadResult
}

// 密封接口的子类都收在本文件里，when 不写 else 也穷尽了所有分支；
// 将来新增一个子类，这里漏写对应分支编译器直接报错——遗漏在编译期暴露，而不是拖到线上
fun render(result: LoadResult): String = when (result) {
    is LoadResult.Success -> "加载成功，共 ${result.items.size} 条：${result.items.joinToString()}"
    is LoadResult.Failure -> "加载失败：${result.message}"
    LoadResult.Loading -> "加载中…"
}

fun main() {
    println(render(LoadResult.Success(listOf("买牛奶", "写周报"))))
    println(render(LoadResult.Failure("网络超时")))
}