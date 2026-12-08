package kz.aeromind.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kz.aeromind.data.Settings
import java.util.concurrent.TimeUnit

object Scheduler {
    private const val NAME = "air-check"

    /** Фоновая проверка нужна для предупреждений и виджетов. Точность расписания зависит от Android. */
    fun apply(context: Context, settings: Settings, hasWidgets: Boolean = kz.aeromind.widget.Widgets.any(context)) {
        val wm = WorkManager.getInstance(context)
        if (!settings.alertsEnabled && !hasWidgets) {
            wm.cancelUniqueWork(NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<AirCheckWorker>(30, TimeUnit.MINUTES, 10, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        wm.enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
