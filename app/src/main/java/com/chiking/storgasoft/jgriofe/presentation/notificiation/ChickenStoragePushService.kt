package com.chiking.storgasoft.jgriofe.presentation.notificiation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.os.bundleOf
import com.chiking.storgasoft.ChikenStorageActivity
import com.chiking.storgasoft.R
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

private const val CHICKEN_STORAGE_CHANNEL_ID = "chicken_storage_notifications"
private const val CHICKEN_STORAGE_CHANNEL_NAME = "ChickenStorage Notifications"
private const val CHICKEN_STORAGE_NOT_TAG = "ChickenStorage"

class ChickenStoragePushService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Обработка notification payload
        remoteMessage.notification?.let {
            if (remoteMessage.data.contains("url")) {
                chickenStorageShowNotification(it.title ?: CHICKEN_STORAGE_NOT_TAG, it.body ?: "", data = remoteMessage.data["url"])
            } else {
                chickenStorageShowNotification(it.title ?: CHICKEN_STORAGE_NOT_TAG, it.body ?: "", data = null)
            }
        }

        // Обработка data payload
        if (remoteMessage.data.isNotEmpty()) {
            chickenStorageHandleDataPayload(remoteMessage.data)
        }
    }

    private fun chickenStorageShowNotification(title: String, message: String, data: String?) {
        val chickenStorageNotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Создаем канал уведомлений для Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHICKEN_STORAGE_CHANNEL_ID,
                CHICKEN_STORAGE_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            chickenStorageNotificationManager.createNotificationChannel(channel)
        }

        val chickenStorageIntent = Intent(this, ChikenStorageActivity::class.java).apply {
            putExtras(bundleOf(
                "url" to data
            ))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val chickenStoragePendingIntent = PendingIntent.getActivity(
            this,
            0,
            chickenStorageIntent,
            PendingIntent.FLAG_UPDATE_CURRENT
        )

        val chickenStorageNotification = NotificationCompat.Builder(this, CHICKEN_STORAGE_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.chicken_storage_noti_ico)
            .setAutoCancel(true)
            .setContentIntent(chickenStoragePendingIntent)
            .build()

        chickenStorageNotificationManager.notify(System.currentTimeMillis().toInt(), chickenStorageNotification)
    }

    private fun chickenStorageHandleDataPayload(data: Map<String, String>) {
        data.forEach { (key, value) ->
            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Data key=$key value=$value")
        }
    }
}