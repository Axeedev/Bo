package com.example.keeplink.ai

import dev.magus.database.model.MeetingDto
import org.mongodb.kbson.ObjectId

interface AiRepository {
    suspend fun generateMeetingTopics(meetingId: String): Result<MeetingDto>
}