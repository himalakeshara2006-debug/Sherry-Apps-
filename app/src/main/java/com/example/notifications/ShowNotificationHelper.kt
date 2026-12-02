package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.localization.AppLanguage
import com.example.model.CloudDramaGroup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShowNotificationHelper {
    private const val CHANNEL_ID = "jahuta_show_alerts"
    private const val CHANNEL_NAME = "Jahuta Next Show Alerts"
    private const val CHANNEL_DESC = "Day-of reminders for followed Jahuta drama groups"

    fun todayIsoDate(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showKeyFor(group: CloudDramaGroup): String {
        return "${group.id}|${group.nextShowDate.trim()}|${group.nextShowTime.trim()}"
    }

    fun postFollowedShowNotification(
        context: Context,
        group: CloudDramaGroup,
        language: AppLanguage
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            group.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isSi = language == AppLanguage.SI
        val locationText = listOf(group.nextShowTown.trim(), group.nextShowVillage.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
        val timeText = group.nextShowTime.trim().ifEmpty { if (isSi) "රාත්‍රී" else "Evening" }

        val title = if (isSi) {
            "අද සංදර්ශනයක්! • ${group.groupName}"
        } else {
            "Show Today! • ${group.groupName}"
        }
        val body = if (isSi) {
            "අද දින මෙම කලාසංගමය සංදර්ශනයක් පවත්වයි: $locationText • වේලාව: $timeText"
        } else {
            "Live Jahuta show today at $locationText • Time: $timeText"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_jahuta_emblem)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(group.id.hashCode(), notification)
            true
        }.getOrDefault(false)
    }
}
