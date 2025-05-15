package com.example.keeplink.ai

import dev.magus.database.model.MeetingDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface AiFeatureApi {
    @POST("/api/contact/generate-topics/{id}")
    suspend fun send(@Path("id") id: String) : Response<MeetingDto>
}