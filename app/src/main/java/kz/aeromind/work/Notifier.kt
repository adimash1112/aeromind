package kz.aeromind.work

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
import kz.aeromind.MainActivity
import kz.aeromind.R
import kz.aeromind.domain.Alert
import kz.aeromind.domain.AlertSource
import kz.aeromind.domain.AqiCategory

object Notifier {
    private const val CHANNEL = "air-alerts"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(CHANNEL, "Ухудшение воздуха", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Предупреждения, когда воздух становится вредным"
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canNotify(context: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Одновременные срабатывания разных источников объединяются в одно уведомление. Без ожидания DeepSeek. */
    fun show(context: Context, district: String, alerts: List<Alert>) {
        if (alerts.isEmpty() || !canNotify(context)) return
        val worst = alerts.maxBy { it.aqi }
        val lines = alerts.sortedBy { it.source.ordinal }.map { a ->
            if (a.source == AlertSource.MODEL) "По расчёту для города (US AQI ${a.aqi}, модель CAMS)"
            else "По станции рядом (индекс ${a.aqi}, расчёт NowCast)"
        }
        val advice = if (worst.category.level >= AqiCategory.UNHEALTHY.level) "Лучше меньше быть на улице."
        else "Детям и пожилым лучше меньше быть на улице."
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${worst.category.title} · $district")
            .setContentText(advice)
            .setStyle(NotificationCompat.BigTextStyle().bigText((listOf(advice) + lines).joinToString("\n")))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(1, notification)
        } catch (_: SecurityException) {
        }
    }
}
