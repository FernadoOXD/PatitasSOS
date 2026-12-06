package com.upchiapas.kt_template.data.fcm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.upchiapas.kt_template.MainActivity
import com.upchiapas.kt_template.R

class PatitasFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        const val EXTRA_TARGET_ROUTE = "targetRoute"
        const val EXTRA_RESOURCE_ID = "resourceId"
        private const val CHANNEL_ID = "patitassos_alerts_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // TODO: En una implementación completa, aquí se debería enviar el nuevo token al servidor
        // Por ahora, el token se envía en login/register/logout
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification
        val data = message.data

        val title = notification?.title ?: data["title"] ?: "PatitasSOS"
        val body = notification?.body ?: data["body"] ?: "Tienes una nueva notificación"
        val eventType = data["eventType"]
        val targetRoute = data["targetRoute"]
        val resourceId = data["resourceId"]

        showNotification(title, body, targetRoute, resourceId)
    }

    private fun showNotification(
        title: String,
        body: String,
        targetRoute: String?,
        resourceId: String?,
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (targetRoute != null) {
                putExtra(EXTRA_TARGET_ROUTE, targetRoute)
            }
            if (resourceId != null) {
                putExtra(EXTRA_RESOURCE_ID, resourceId)
            }
        }

        val pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            pendingIntentFlags,
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
    }
}
