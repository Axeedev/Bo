package com.example.keeplink

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.example.keeplink.presentation.notifications.NotificationChannels
import com.example.keeplink.workers.scheduleContactNotificationWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class KeepLinkApplication : Application(), Configuration.Provider  {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        WorkManager.getInstance(applicationContext).cancelAllWork()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannels()
        }
        val workManager = WorkManager.getInstance(applicationContext)
        scheduleContactNotificationWorker(workManager)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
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
