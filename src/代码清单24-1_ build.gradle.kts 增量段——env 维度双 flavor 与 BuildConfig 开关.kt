// 校验函数放在 android{} 外、脚本顶层：配置期（Sync/打包前）就执行，
// 地址写错当场报可读错误，不拖到装上包才发现连错了环境
// 为什么抽成函数：dev 与 prod 两处 buildConfigField 共用同一道门，
// 规矩只写一遍，将来加第三个环境（如 staging）也躲不开校验
fun requireHttpsBaseUrl(url: String): String {
    // require 守「有」：空串说明对应 flavor 忘了配基址，直接指路
    require(url.isNotBlank()) { "BASE_URL 配置为空：请为对应 flavor 补上 buildConfigField" }
    // check 守「对」：明文 http 在传输链路上不加密，用户数据会被中间人看光
    check(url.startsWith("https://")) { "BASE_URL 必须以 https:// 开头，当前值不合规：$url" }
    return url
}

// android{} 块内增量段（与清单 4-6 的既有内容合并在同一个 android{} 里，不是另起一块）：
android {
    // …… compileSdk / defaultConfig 等既有段保持不动 ……

    // flavorDimensions 先声明维度名，下面的 dev/prod 各自认领这个维度；
    // 截至 AGP 9.5.0 版本，DSL 写法即如此：先立维度，再挂 flavor
    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            // 后缀拼进 applicationId：真机上的包名变成 com.example.bookshelf.dev，
            // 开发包与正式包得以在同一台手机共存，互不覆盖、对照测试两不误
            applicationIdSuffix = ".dev"
            // 结尾的斜杠不是随手写的：Retrofit（截至 3.0.0 版本）要求 baseUrl
            // 必须以 / 结尾，否则拼路径时最后一段会被当作文件名丢掉，Builder 装配阶段直接抛可读异常
            buildConfigField("String", "BASE_URL", "\"${requireHttpsBaseUrl("https://dev.bookshelf.example.com/")}\"")
        }
        create("prod") {
            dimension = "env"
            // 正式环境不加任何后缀：applicationId 保持 com.example.bookshelf 原样
            buildConfigField("String", "BASE_URL", "\"${requireHttpsBaseUrl("https://api.bookshelf.example.com/")}\"")
        }
    }

    buildFeatures {
        compose = true
        // 显式开启 BuildConfig 生成：不依赖任何 AGP 默认值，开关白纸黑字声明在案，
        // 生成即有保证——BASE_URL 就住在编译期生成的 BuildConfig 里，
        // 这个开关一旦缺位，清单 24-2 的 BuildConfig 引用直接编译失败
        buildConfig = true
    }
}