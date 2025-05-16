package com.example.keeplink.presentation.notifications

data class NotificationChannel(val id: String, val name: String)

class NotificationChannels {
    companion object {
        val contactNotificationChannel = NotificationChannel("contact_notification", "Contact Notifications")
        val topicsGenerationChannel = NotificationChannel("topics_generation_status", "Topics Generation Status")
    }
}