  /**
   * 生成 Api 类组装配置：token 经 ktor Auth bearer 插件注入——生成层 `authentications` 为 null（jvm-ktor client
   * 模式未注册鉴权方案），`setBearerToken` 是死路，实证 2026-10-19。 生成 Api 类（AuthApi 等）即 ApiClient 子类，构造传 baseUrl +
   * 本配置即可，无需外层 ApiClient。
   */
  fun bearerClientConfig(tokens: TokenHolder): (HttpClientConfig<*>) -> Unit = { config ->
    config.install(Auth) {
      bearer {
        loadTokens { tokens.accessToken?.let { BearerTokens(accessToken = it, refreshToken = "") } }
      }
    }
  }