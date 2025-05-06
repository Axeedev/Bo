package com.example.keeplink

import android.app.Application
import com.example.keeplink.workers.scheduleContactNotificationWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KeepLinkApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleContactNotificationWorker(this)
    }
}
