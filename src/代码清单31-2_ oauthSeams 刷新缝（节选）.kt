refreshToken = { currentRefreshToken, clientId ->
  guard {
    val token =
        refreshCall(
            store,
            tokens,
            TokenRequest(
                grantType = TokenRequest.GrantType.refresh_token,
                clientId = clientId,
                refreshToken = currentRefreshToken,
            ),
        )
    tokens.accessToken = token.accessToken
    tokens.refreshToken = token.refreshToken
    token
  }
},