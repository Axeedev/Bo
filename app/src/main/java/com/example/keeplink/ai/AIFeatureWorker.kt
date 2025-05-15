package com.example.keeplink.ai

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class AIFeatureWorker(
    context: Context,
    workerParameters: WorkerParameters,
    private val aiRepositoryImpl: AiRepository
): Worker(context,workerParameters) {
    override fun doWork(): Result {
        TODO()
    }
}