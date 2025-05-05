package com.example.keeplink.auth

sealed class TokensKeys(val key: String) {
    companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_ACCESS_TOKEN_EXPIRATION = "access_token_expiration"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_REFRESH_TOKEN_EXPIRATION = "refresh_token_expiration"
        const val USER_ID = "user_id"
    }
}