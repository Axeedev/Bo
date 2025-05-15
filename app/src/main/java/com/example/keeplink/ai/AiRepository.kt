package com.example.keeplink.ai

interface AiRepository {

    suspend fun getMeeting(id: String)
}