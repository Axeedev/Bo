package com.example.keeplink.ai

import android.util.Log
import data.MongoRepository
import dev.magus.database.model.toRealmModel
import sync.SyncRepository

class AiRepositoryImpl(
    private val mongoRepository: MongoRepository,
    private val aiFeatureApi: AiFeatureApi,
    private val syncRepositoryImpl: SyncRepository
) : AiRepository {
    override suspend fun getMeeting(id: String) {
        syncRepositoryImpl.synchronize()
        try {
            Log.d(AI_REPO_IMPL, "trying to send meeting's id...")
            val response = aiFeatureApi.send(id)
            if (response.isSuccessful){
                response.body()?.let {
                    Log.d(AI_REPO_IMPL, "got following body: $it")
                    mongoRepository.updateMeeting(it.toRealmModel(), System.currentTimeMillis())
                }
            } else {
                Log.d(AI_REPO_IMPL, "Response is not successful")
            }

        }
        catch (e: Exception){
            Log.d(AI_REPO_IMPL, "${e.printStackTrace()}")
        }
    }
    companion object{
        const val AI_REPO_IMPL = "AiRepositoryImpl"
    }
}