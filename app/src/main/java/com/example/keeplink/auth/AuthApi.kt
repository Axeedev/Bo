package com.example.keeplink.auth

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/signup")
    suspend fun signUp(
        @Body request: SignUpRequest
    ): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun signIn(
        @Body request: SignInRequest
    ): Response<AuthResponse>

    @GET("authenticate")
    suspend fun authenticate(
        @Header("Authorization") accessToken: String // todo make an interceptor which will add token to all requests
    )

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Header("Cookie") refreshToken: String
    ): Response<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout()

    @POST("api/auth/check-account")
    suspend fun isUserRegistered(
        @Body request: IsUserRegisteredRequest
    ): IsUserRegisteredResponse
}