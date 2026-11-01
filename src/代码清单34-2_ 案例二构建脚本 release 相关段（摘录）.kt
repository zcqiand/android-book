android {
  namespace = "io.xr.harness"
  compileSdk = 37
  defaultConfig {
    applicationId = "io.xr.harness"
    minSdk = 29
    targetSdk = 37
    versionCode = 1
    versionName = "0.1.0"
  }
  buildFeatures { compose = true }

  // 骨架期不出 release 件；assembleDebug 是 L3 诚实断言，签名配置 Phase 1+ 再立
  buildTypes { release { isMinifyEnabled = false } }
}

kotlin { jvmToolchain(21) }