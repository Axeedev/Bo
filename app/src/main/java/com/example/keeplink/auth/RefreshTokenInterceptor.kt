package com.example.keeplink.auth

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class RefreshTokenInterceptor(private val context: Context) : Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val cookies = response.headers("Set-Cookie")
        for (cookie in cookies) {
            if (cookie.contains("refreshToken")) {
                val refreshToken = cookie.substringAfter("refreshToken=").substringBefore(";")
                saveRefreshToken(refreshToken)
            }
        }
        return response
    }

    private fun saveRefreshToken(refreshToken: String) {
         val sharedPreferences = context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE) //todo AuthPrefs?
         sharedPreferences.edit()
             .putString(TokensKeys.KEY_REFRESH_TOKEN, refreshToken)
             .apply()
    }
}