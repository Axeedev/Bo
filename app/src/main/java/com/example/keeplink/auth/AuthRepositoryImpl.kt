package com.example.keeplink.auth

import android.content.SharedPreferences
import android.util.Log
import data.MongoRepository
import dev.magus.database.model.ContactDto
import dev.magus.database.model.toDto
import kotlinx.coroutines.flow.first
import okhttp3.Headers
import retrofit2.HttpException
import retrofit2.Response
import sync.SyncRepository
import sync.SyncResult
import sync.Test
import javax.inject.Inject
import androidx.core.content.edit

const val AUTH_REPOSITORY_IMPL_TAG = "AuthRepositoryImpl"

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val preferences: SharedPreferences,
    private val mongoRepositoryImpl: MongoRepository,
    private val syncRepositoryImpl: SyncRepository,
) : AuthRepository {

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
            preferences.edit(commit = true) { putBoolean("new_user", true) }
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "New user")
            checkExistingContacts(preferences)
            AuthResult.Authorized()
        } catch (exception: HttpException) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "Caught Http exception $exception")
            if (exception.code() == 401) {
                AuthResult.Unauthorized(UnauthorizedReason.WRONG_PASSWORD)
            } else if (exception.code() in 500..599) {
                AuthResult.Unauthorized(UnauthorizedReason.SERVER_ERROR)
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "Caught unknown exception $exception")
            AuthResult.UnknownError()
        }
    }

    override suspend fun signIn(phoneNumber: String, password: String): AuthResult<Unit> {
        return try {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "Started")
            val response = api.signIn(
                request = SignInRequest(
                    phoneNumber = phoneNumber,
                    password = password
                )
            )
            Log.d(AUTH_REPOSITORY_IMPL_TAG, " token access: ${response.body()?.accessToken}")
            if (response.code() in 200..299) {
                saveTokens(response)
                checkExistingContacts(preferences)
                AuthResult.Authorized()
            } else if (response.code() == 401) {
                AuthResult.Unauthorized(UnauthorizedReason.WRONG_PASSWORD)
            } else if (response.code() in 500..599) {
                AuthResult.Unauthorized(UnauthorizedReason.SERVER_ERROR)
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                AuthResult.Unauthorized(UnauthorizedReason.WRONG_PASSWORD)
            } else if (exception.code() in 500..599) {
                AuthResult.Unauthorized(UnauthorizedReason.SERVER_ERROR)
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, exception.printStackTrace().toString())
            AuthResult.UnknownError()
        }
    }

    override suspend fun authenticate(): AuthResult<Unit> {
        return try {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "Auth check")
            val refreshTokenExpiration =
                preferences.getLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, 0L);
            if (refreshTokenExpiration < System.currentTimeMillis()) {
                Log.d(AUTH_REPOSITORY_IMPL_TAG, "Outdated refresh token, unauth")
                return AuthResult.Unauthorized(UnauthorizedReason.NOT_AUTHENTICATED)
            }

            val accessTokenExpiration =
                preferences.getLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, 0L);
            if (accessTokenExpiration < System.currentTimeMillis()) {
                Log.d(AUTH_REPOSITORY_IMPL_TAG, "Outdated access token, lets refresh")
                val refreshToken = preferences.getString(TokensKeys.KEY_REFRESH_TOKEN, null)
                if (refreshToken != null) {
                    Log.d(AUTH_REPOSITORY_IMPL_TAG, "Outdated access token, refresh")
                    val response = api.refreshToken(refreshToken)
                    saveTokens(response)
                    checkExistingContacts(preferences)

                    return AuthResult.Authorized()
                } else {
                    Log.d(AUTH_REPOSITORY_IMPL_TAG, "Outdated access token, unauth")
                    return AuthResult.Unauthorized(UnauthorizedReason.NOT_AUTHENTICATED)
                }
            }

            Log.d(AUTH_REPOSITORY_IMPL_TAG, "All tokens are OK, do auth")
            val accessToken = preferences.getString(TokensKeys.KEY_ACCESS_TOKEN, null)
            if (accessToken != null) {
                checkExistingContacts(preferences)
//                api.authenticate(accessToken)
                return AuthResult.Authorized()
            } else {
                return AuthResult.Unauthorized(UnauthorizedReason.NOT_AUTHENTICATED)
            }
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                AuthResult.Unauthorized(UnauthorizedReason.WRONG_PASSWORD)
            } else if (exception.code() in 500..599) {
                AuthResult.Unauthorized(UnauthorizedReason.SERVER_ERROR)
            } else {
                AuthResult.UnknownError()
            }
        } catch (exception: Exception) {
            AuthResult.UnknownError()
        }
    }

    override suspend fun checkPhoneNumber(
        phoneNumber: String
    ): IsUserRegisteredResult<Unit> {
        Log.d(AUTH_REPOSITORY_IMPL_TAG, "Started checkPhoneNumber")
        try {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "Got phone number $phoneNumber")
            val response = api.isUserRegistered(
                request = IsUserRegisteredRequest(
                    phoneNumber = phoneNumber
                )
            )
            if (response.exists) {
                return IsUserRegisteredResult.IsRegistered()
            } else {
                return IsUserRegisteredResult.IsNotRegistered()
            }
        } catch (exception: HttpException) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "HttpException caught ${exception.message()}")
            return IsUserRegisteredResult.UnknownError()
        } catch (exception: Exception) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "Exception caught ${exception}")
            return IsUserRegisteredResult.UnknownError()
        }
    }

    private fun saveTokens(response: Response<AuthResponse>) {
        val authResponse: AuthResponse = response.body() ?: return

        try {
            val (refreshToken, refreshTokenDuration) = extractRefreshTokenFromHeaders(response.headers())
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "refresh: $refreshToken, $refreshTokenDuration")
            if (refreshToken == null || refreshTokenDuration == null) {
                Log.e(
                    AUTH_REPOSITORY_IMPL_TAG,
                    "Got null refreshToken or its duration, auth failed"
                )
                return
            }
            val refreshTokenExpiration =
                System.currentTimeMillis() + refreshTokenDuration.toLong() * 1000
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "refresh token duration parsed: $refreshTokenDuration")


            val accessToken = authResponse.accessToken
            val userId = authResponse.userId
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "id got : $userId")
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "access token $accessToken")
            val responseBody = response.body()
            val accessTokenExpiration: Long
            if (responseBody != null) {
                accessTokenExpiration =
                    System.currentTimeMillis() + responseBody.accessTokenDuration.toLong() * 1000
            } else {
                Log.e(AUTH_REPOSITORY_IMPL_TAG, "Got null response body")
                return
            }

            Log.d("AuthRepositoryImpl", "set user id to $userId")
            preferences.edit {
                apply {
                    putString(TokensKeys.USER_ID, userId)
                    putString(TokensKeys.KEY_ACCESS_TOKEN, accessToken)
                    putLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, accessTokenExpiration)
                    putString(TokensKeys.KEY_REFRESH_TOKEN, refreshToken)
                    putLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, refreshTokenExpiration)
                }
            }
        } catch (exception: Exception) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "Exception while saving tokens from server: $exception")
        }
    }

    private fun extractRefreshTokenFromHeaders(headers: Headers): Pair<String?, String?> {
        var refreshToken: String? = null
        var refreshTokenDuration: String? = null
        val cookies = headers.values("Set-Cookie")
        for (cookie in cookies) {
            if (cookie.startsWith("refreshToken=")) {
                refreshToken = cookie.substringAfter("refreshToken=").substringBefore(";")
                refreshTokenDuration = cookie
                    .substringAfter("Max-Age=", "")
                    .substringBefore(";")
            }
        }
        if (refreshTokenDuration == null) {
            Log.e(AUTH_REPOSITORY_IMPL_TAG, "refresh duration not found in cookie")
        }
        return Pair(refreshToken, refreshTokenDuration)
    }

    private suspend fun checkExistingContacts(preferences: SharedPreferences) {
        val contacts = mutableListOf<ContactDto>()
        mongoRepositoryImpl.getAllContacts().first().map {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, it.toString())
            contacts.add(it.toDto())
        }
        Log.d(AUTH_REPOSITORY_IMPL_TAG, "Request done!")
        if (preferences.getString("access_token", "") != null) {
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "In the scope!")
            val response= syncRepositoryImpl.sendContacts(contacts = contacts.toList())
            Log.d(AUTH_REPOSITORY_IMPL_TAG, "response: $response")
        }
    }
}
