package com.example.keeplink.ai

import dev.magus.database.model.MeetingDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AiFeatureApi {
    @POST("")//endpoint is required
    suspend fun send(@Body id: String) : Response<MeetingDto>
}