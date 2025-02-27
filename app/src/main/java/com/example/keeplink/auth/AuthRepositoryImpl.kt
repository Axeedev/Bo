package com.example.keeplink.auth

import android.content.SharedPreferences
import android.util.Log
import retrofit2.HttpException

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val preferences: SharedPreferences
): AuthRepository {
    override suspend fun signUp(
        phoneNumber: String,
        password: String,
        userName: String
    ): AuthResult<Unit> {
        return try {
            val response = api.signUp(
                request = SignUpRequest(
                    phoneNumber = phoneNumber,
                    password = password,
                    userName = userName
                )
            )
            saveAccessToken(response)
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
            saveAccessToken(response)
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
            val refreshTokenExpiration = preferences.getLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, 0L);
            if (refreshTokenExpiration < System.currentTimeMillis()) {
                return AuthResult.Unauthorized()
            }

            val accessTokenExpiration = preferences.getLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, 0L);
            if (accessTokenExpiration < System.currentTimeMillis()) {
                val refreshToken = preferences.getString(TokensKeys.KEY_REFRESH_TOKEN, null)
                if (refreshToken != null) {
                    val response = api.refreshToken(refreshToken)
                    saveAccessToken(response)
                    api.authenticate(response.accessToken)
                    return AuthResult.Authorized()
                } else {
                    return AuthResult.Unauthorized()
                }
            }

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
            val response = api.isUserRegistered(
                request = IsUserRegisteredRequest(
                    phoneNumber = phoneNumber
                )
            )
            println("Before accessing field flag")
            response.isUserRegistered
        } catch (exception: HttpException) {
            Log.e("AuthRepositoryImpl", "HttpException caught ${exception.message()}")
            false
        } catch (exception: Exception) {
            Log.e("AuthRepositoryImpl", "Exception caught ${exception}")
            false
        }
    }

    private fun saveAccessToken(response: AuthResponse) {
        val expirationTimestamp = System.currentTimeMillis() + (response.accessTokenDuration * 1000L)
        preferences.edit()
            .putString(TokensKeys.KEY_ACCESS_TOKEN, response.accessToken)
            .putLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, expirationTimestamp)
            .apply()
    }


}
