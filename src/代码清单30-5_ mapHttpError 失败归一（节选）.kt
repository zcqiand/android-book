  /** 非 2xx → AuthError：401/429 定型，其余解 ErrorResponse.message 透显，解不动报状态码。 */
  fun mapHttpError(status: Int, bodyText: String?): AuthError =
      when (status) {
        HttpStatusCode.Unauthorized.value -> AuthError.InvalidCredentials()
        HttpStatusCode.TooManyRequests.value -> AuthError.Locked()
        else -> {
          val message =
              bodyText
                  ?.let {
                    runCatching { json.decodeFromString<ErrorResponse>(it).message }.getOrNull()
                  }
                  ?.takeIf { it.isNotBlank() }
          AuthError.Server(message ?: "服务器错误（HTTP $status）")
        }
      }