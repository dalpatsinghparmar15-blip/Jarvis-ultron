package com.jarvis.ultra

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder

class JarvisWakeService : Service() {

    override fun onCreate() {
        super.onCreate()

        val channelId = "jarvis_wake"

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                "JARVIS Wake Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("JARVIS ULTRA")
            .setContentText("Wake service is active")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .build()

        startForeground(1, notification)
    }

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int = START_NOT_STICKY

    override fun onBind(intent: Intent?): IBinder? = null
}
0

