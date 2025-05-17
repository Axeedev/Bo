package com.example.keeplink.ai

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.WorkerParameters
import org.mongodb.kbson.ObjectId

import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Worker
import com.example.keeplink.ai.AuthorizationException
import com.example.keeplink.ai.ServerException
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.runBlocking
import java.io.IOException
import javax.inject.Inject

private const val TAG = "GenerateTopicsWorker"

@HiltWorker
class GenerateTopicsWorker @AssistedInject constructor(
    private val aiRepository: AiRepository,
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
) : CoroutineWorker(context, params) {
    private val aiRepo = aiRepository
    private val workManager: WorkManager = WorkManager.getInstance(context)

    init {
        Log.d(TAG, "GenerateTopicsWorker created")
    }

    companion object {
        const val KEY_MEETING_ID = "meetingId"
        const val KEY_ERROR_MESSAGE = "errorMessage"
    }

    override suspend fun doWork(): Result {
        val meetingIdString = inputData.getString(KEY_MEETING_ID)
            ?: return Result.failure()

        Log.d(TAG, "meeting id is not null")
        return try {
            Log.d(TAG, "convert id to objectid, send request to server")
            val result = runBlocking { aiRepo.generateMeetingTopics(meetingIdString) }
            Log.d(TAG, "got result from server: $result")

            when {
                result.isSuccess -> {
                    enqueueNotificationWorker(meetingIdString)
                    Result.success()
                }
                result.isFailure -> {
                    val exception = result.exceptionOrNull()
                    val errorMessage = when (exception) {
                        is AuthorizationException -> "Ошибка авторизации на сервере"
                        is ServerException -> "Внутренняя ошибка сервера"
                        is IOException -> "Ошибка сети, попробуйте позже"
                        else -> "Неизвестная ошибка: ${exception?.message}"
                    }
                    val outputData = Data.Builder()
                        .putString(KEY_ERROR_MESSAGE, errorMessage)
                        .build()
                    Result.failure(outputData)
                }
                else -> Result.failure()
            }
        } catch (e: IOException) {
            Result.retry()
        } catch (e: Exception) {
            Log.e(TAG, "Exception caught in worker generate topics: $e, ${e.printStackTrace()}")
            val outputData = Data.Builder()
                .putString(KEY_ERROR_MESSAGE, "Неизвестная ошибка: ${e.message}")
                .build()
            Result.failure(outputData)
        }
    }

    private fun enqueueNotificationWorker(meetingId: String) {
        val inputData = Data.Builder()
            .putString(KEY_MEETING_ID, meetingId)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<GeneratedTopicsNotificationsWorker>()
            .setInputData(inputData)
            .build()

        workManager.enqueue(workRequest)
    }
}