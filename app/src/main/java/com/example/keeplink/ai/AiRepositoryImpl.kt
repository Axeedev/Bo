package com.example.keeplink.ai
import android.util.Log
import data.MongoRepository
import dev.magus.database.model.MeetingDto
import dev.magus.database.model.toRealmModel
import retrofit2.HttpException
import sync.SyncRepository
import java.io.IOException

class AiRepositoryImpl(
    private val mongoRepository: MongoRepository,
    private val aiFeatureApi: AiFeatureApi,
    private val syncRepository: SyncRepository
) : AiRepository {

    override suspend fun generateMeetingTopics(meetingId: String): Result<MeetingDto> {
        return try {
            syncRepository.synchronize()
            Log.i(TAG, "Sending meeting ID: $meetingId")

            val response = aiFeatureApi.generate(meetingId.toString())
            Log.i(TAG, "Got response, code: ${response.code()}")
            if (response.isSuccessful) {
                response.body()?.let { meeting ->
                    Log.i(TAG, "Received meeting: $meeting")
                    mongoRepository.updateMeeting(meeting.toRealmModel(), meeting.updatedAtServer ?: System.currentTimeMillis())
                    Result.success(meeting)
                } ?: run {
                    Log.i(TAG, "Response body is null")
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                Log.i(TAG, "API request failed with code: ${response.code()}")
                when (response.code()) {
                    403 -> Result.failure(AuthorizationException("Ошибка авторизации на сервере"))
                    500 -> Result.failure(ServerException("Внутренняя ошибка сервера"))
                    else -> Result.failure(Exception("Неизвестная ошибка: ${response.code()}"))
                }
            }
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP error: ${e.message()}", e)
            when (e.code()) {
                403 -> Result.failure(AuthorizationException("Ошибка авторизации на сервере"))
                500 -> Result.failure(ServerException("Внутренняя ошибка сервера"))
                else -> Result.failure(e)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error: ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error: ${e.message}", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "AiRepositoryImpl"
    }
}

class AuthorizationException(message: String) : Exception(message)
class ServerException(message: String) : Exception(message)