import java.util.Properties

// local.properties 在工程根目录（与 gradlew 同级），本就默认不入仓；
// 签名凭据优先读它，CI 机器上没有这个文件时再退回环境变量
val uploadKeystoreProperties = Properties().apply {
    val propertiesFile = rootProject.file("local.properties")
    if (propertiesFile.exists()) {
        // use 块保证流无论成败都关闭：配置脚本跑成千上万次，句柄不能靠运气
        propertiesFile.inputStream().use { load(it) }
    }
}

// 单点取值函数：local.properties 有则用之，没有落到环境变量，两处全空就带路标报错
// 为什么收拢成一个函数：四项凭据（路径与三个密码字段）共用同一条查找链与同一份报错，
// 报错里直接写明「去哪生成、放哪」，新人第一次配也不会卡死
fun uploadCredential(propertyKey: String, envKey: String): String =
    uploadKeystoreProperties.getProperty(propertyKey)
        ?: System.getenv(envKey)
        ?: throw GradleException(
            "签名凭据缺失：$propertyKey（local.properties）与 $envKey（环境变量）均未配置。" +
            "请先按清单 24-3 用 keytool 生成 keystore，再把路径与密码写入 local.properties" +
            "（该文件与 keystore 文件一律不入仓库）"
        )

// android{} 块内增量段：
android {
    // …… 既有段保持不动 ……
    signingConfigs {
        create("upload") {
            val storeFilePath = uploadCredential("uploadStoreFile", "UPLOAD_STORE_FILE")
            val resolvedStoreFile = rootProject.file(storeFilePath)
            // 配置期就验文件在不在：路径写错当场报可读错误，
            // 不拖到打包最后一步签名时才用一个裸路径异常把人砸懵
            require(resolvedStoreFile.exists()) {
                "找不到 keystore 文件：$resolvedStoreFile。" +
                "请确认 local.properties 中 uploadStoreFile 写的是相对工程根目录的正确路径，" +
                "或按清单 24-3 生成后放到该位置"
            }
            storeFile = resolvedStoreFile
            storePassword = uploadCredential("uploadStorePassword", "UPLOAD_STORE_PASSWORD")
            keyAlias = uploadCredential("uploadKeyAlias", "UPLOAD_KEY_ALIAS")
            keyPassword = uploadCredential("uploadKeyPassword", "UPLOAD_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            // …… minify 等既有配置保持不动 ……
            // release 挂上传签名：截至 AGP 9.5.0 版本，signingConfig 即按此挂接；
            // 挂上它，本地打出的 AAB 与商店验签标准才一致，装机验证（清单 24-6）也依赖它
            signingConfig = signingConfigs.getByName("upload")
        }
    }
}

// —— 配套两处交底（改的不是本文件，务必同步落盘）——
// ① local.properties（工程根目录）追加四行；密码字段一律真实值本地填、占位绝不示范：
//    uploadStoreFile=upload-keystore.jks
//    uploadStorePassword=********
//    uploadKeyAlias=upload
//    uploadKeyPassword=********
// ② .gitignore 必须包含 *.jks 与 local.properties 两条：
//    keystore 丢了轻则走一轮上传密钥重置（直接分发场景则无法补办）、
//    泄露等同交出应用更新权，而「不入仓」不能靠自觉，要靠 .gitignore 这道机械防线兜底