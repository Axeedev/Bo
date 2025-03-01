package com.example.keeplink.auth

import android.content.SharedPreferences
import android.util.Log
import okhttp3.Headers
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val preferences: SharedPreferences
): AuthRepository {
    override suspend fun signUp(
        phoneNumber: String,
        password: String,
        username: String
    ): AuthResult<Unit> {
        return try {
            val response = api.signUp(
                request = SignUpRequest(
                    phoneNumber = phoneNumber,
                    password = password,
                    username = username
                )
            )
            saveTokens(response)
            AuthResult.Authorized()
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                AuthResult.Unauthorized()
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            AuthResult.UnknownError()
        }
    }

    override suspend fun signIn(phoneNumber: String, password: String): AuthResult<Unit> {
        return try {
            val response = api.signIn(
                request = SignInRequest(
                    phoneNumber = phoneNumber,
                    password = password
                )
            )
            saveTokens(response)
            AuthResult.Authorized()
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                AuthResult.Unauthorized()
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            AuthResult.UnknownError()
        }
    }

    override suspend fun authenticate(): AuthResult<Unit> {
        return try {
            Log.d("AuthRepositoryImpl", "Auth check")
            val refreshTokenExpiration = preferences.getLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, 0L);
            if (refreshTokenExpiration < System.currentTimeMillis()) {
                Log.d("AuthRepositoryImpl", "Outdated refresh token, unauth")
                return AuthResult.Unauthorized()
            }

            val accessTokenExpiration = preferences.getLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, 0L);
            if (accessTokenExpiration < System.currentTimeMillis()) {
                Log.d("AuthRepositoryImpl", "Outdated access token, lets refresh")
                val refreshToken = preferences.getString(TokensKeys.KEY_REFRESH_TOKEN, null)
                if (refreshToken != null) {
                    Log.d("AuthRepositoryImpl", "Outdated access token, refresh")
                    val response = api.refreshToken(refreshToken)
                    saveTokens(response)
                    return AuthResult.Authorized()
                } else {
                    Log.d("AuthRepositoryImpl", "Outdated access token, unauth")
                    return AuthResult.Unauthorized()
                }
            }

            Log.d("AuthRepositoryImpl", "All tokens are OK, do auth")
            val accessToken = preferences.getString(TokensKeys.KEY_ACCESS_TOKEN, null)
            if (accessToken != null) {
                api.authenticate(accessToken)
                return AuthResult.Authorized()
            } else {
                return AuthResult.Unauthorized()
            }
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                AuthResult.Unauthorized()
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            AuthResult.UnknownError()
        }
    }

    override suspend fun checkPhoneNumber(
        phoneNumber: String
    ): Boolean {
        Log.d("AuthRepositoryImpl", "Started checkPhoneNumber")
        return try {
            Log.d("AuthRepositoryImpl", "Got phone number $phoneNumber")
            val response = api.isUserRegistered(
                request = IsUserRegisteredRequest(
                    phoneNumber = phoneNumber
                )
            )
            Log.d("AuthRepositoryImpl", "Before accessing field flag")
            response.exists
        } catch (exception: HttpException) {
            Log.e("AuthRepositoryImpl", "HttpException caught ${exception.message()}")
            false
        } catch (exception: Exception) {
            Log.e("AuthRepositoryImpl", "Exception caught ${exception}")
            false
        }
    }

    private fun saveTokens(response: Response<AuthResponse>) {
        val authResponse: AuthResponse = response.body() ?: return

        val accessToken = authResponse.accessToken
        val accessTokenExpiration = System.currentTimeMillis() + (authResponse.accessTokenDuration * 1000L)

        val refreshToken = extractRefreshTokenFromHeaders(response.headers())
        val refreshTokenExpiration = System.currentTimeMillis() + (authResponse.refreshTokenDuration * 1000L)

        preferences.edit().apply {
            putString(TokensKeys.KEY_ACCESS_TOKEN, accessToken)
            putLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, accessTokenExpiration)
            if (refreshToken != null) {
                putString(TokensKeys.KEY_REFRESH_TOKEN, refreshToken)
                putLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, refreshTokenExpiration)
            } else {
                Log.e("AuthRepositoryImpl", "Got null refresh token, so it was not saved.")
            }
        }.apply()
    }

    private fun extractRefreshTokenFromHeaders(headers: Headers): String? {
        val cookies = headers.values("Set-Cookie")
        for (cookie in cookies) {
            if (cookie.startsWith("refreshToken=")) {
                return cookie.substringAfter("refreshToken=").substringBefore(";")
            }
        }
        return null
    }
}
