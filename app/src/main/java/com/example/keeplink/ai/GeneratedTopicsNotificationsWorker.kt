package com.example.keeplink.ai

import android.Manifest
import android.R
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.keeplink.presentation.notifications.NotificationChannels
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject

@HiltWorker
class GeneratedTopicsNotificationsWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Нет прав, пропускаем
            return Result.success()
        }

        val meetingId = inputData.getString(GenerateTopicsWorker.KEY_MEETING_ID)
            ?: return Result.failure()
        val notification = NotificationCompat.Builder(context, NotificationChannels.topicsGenerationChannel.id)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("Темы для встречи готовы")
            .setContentText("Темы для встречи успешно сгенерированы")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(meetingId.hashCode(), notification)
        }

        return Result.success()
    }
}