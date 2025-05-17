package com.example.keeplink

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.keeplink.ai.AiRepository
import com.example.keeplink.ai.GenerateTopicsWorker
import com.example.keeplink.presentation.notifications.NotificationChannels
import com.example.keeplink.workers.scheduleContactNotificationWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class KeepLinkApplication : Application(), Configuration.Provider  {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        Log.d("KeepLinkApplication", "WorkerFactory initialized: $workerFactory")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannels()
        }
        val workManager = WorkManager.getInstance(applicationContext)
        scheduleContactNotificationWorker(workManager)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {

        val contactChannel = NotificationChannel(
            NotificationChannels.contactNotificationChannel.id,
            NotificationChannels.contactNotificationChannel.name,
            NotificationManager.IMPORTANCE_DEFAULT
        )

        val topicsGenerationStatusChannel = NotificationChannel(
            NotificationChannels.topicsGenerationChannel.id,
            NotificationChannels.topicsGenerationChannel.name,
            NotificationManager.IMPORTANCE_DEFAULT
        )

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(contactChannel)
        notificationManager.createNotificationChannel(topicsGenerationStatusChannel)
    }
}

class CustomWorkerFactory @Inject constructor(
    private val repository: AiRepository
): WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? = GenerateTopicsWorker(repository, appContext, workerParameters)
}
