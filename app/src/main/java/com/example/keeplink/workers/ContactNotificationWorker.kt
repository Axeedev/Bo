package com.example.keeplink.workers

import android.Manifest
import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.keeplink.presentation.notifications.NotificationChannels
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import data.MongoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.collections.isNotEmpty
import kotlin.collections.joinToString
import kotlin.text.first

@HiltWorker
class ContactNotificationWorker @AssistedInject constructor(
    var mongoRepository: MongoRepository,
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val contacts = mongoRepository.getAllContacts().first()
        val notificationContacts = mutableListOf<String>()

        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        for (contact in contacts) {
            val contactDate = Instant
                .fromEpochSeconds(contact._id.timestamp.toLong())
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
            if (today.minus(2, DateTimeUnit.DAY) == contactDate) {
                val contactName = contact.name
                val contactSurname = contact.surname
                if (contactName == null) {
                    continue // for smart-cast
                }
                val contactNameToAdd: String = if (contactSurname != null) {
                    "$contactName ${contactSurname.first()}"
                } else {
                    contactName
                }
                notificationContacts.add(contactNameToAdd)
            }
        }

        if (notificationContacts.isNotEmpty()) {
            sendNotification(notificationContacts)
        }

        return Result.success()
    }

    private fun sendNotification(contacts: List<String>) {
        val notificationManager = NotificationManagerCompat.from(applicationContext)

        // for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NotificationChannels.contactNotificationChannel.id,
                NotificationChannels.contactNotificationChannel.name,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notificationTitle = "Не забудьте развить связь!"
        val notificationDescription = "Вы недавно познакомились с ${contacts.joinToString(", ")}, встретьтесь с ними"

        val notification = NotificationCompat.Builder(applicationContext, "contact_channel")
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(notificationTitle)
            .setContentText(notificationDescription)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        // for Android 13+
        if (ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(1, notification)
        }
    }
}

fun scheduleContactNotificationWorker(workManager: WorkManager) {

    val constraints = Constraints.Builder()
        .build()

    val workRequest = PeriodicWorkRequestBuilder<ContactNotificationWorker>(
        1, TimeUnit.DAYS
    )
        .setConstraints(constraints)
        .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
        .build()

    // Launch task with policy KEEP (save current)
    workManager.enqueueUniquePeriodicWork(
        NotificationChannels.contactNotificationChannel.id,
        ExistingPeriodicWorkPolicy.KEEP,
        workRequest
    )
}

// Calculate delay (here 12:00 e.g.)
private fun calculateInitialDelay(): Long {
    val now = LocalDateTime.now()
    val desired = now.withHour(12).withMinute(0).withSecond(0)
    val delay = if (now.isBefore(desired)) {
        Duration.between(now, desired).toMillis()
    } else {
        Duration.between(now, desired.plusDays(1)).toMillis()
    }
    return delay
}