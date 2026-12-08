package kz.aeromind.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kz.aeromind.LocateResult
import kz.aeromind.domain.HOUR_MS
import kz.aeromind.domain.adviceSignature
import kz.aeromind.domain.evaluateAlerts
import kz.aeromind.repo
import kz.aeromind.widget.Widgets

class AirCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val repo = applicationContext.repo
        val settings = repo.settings.value
        // Фоновое местоположение — только если пользователь включил его отдельно и дал разрешение.
        if (settings.backgroundLocation && settings.manualDistrict == null && repo.locator.hasBackground()) {
            repo.locate() as? LocateResult.Ok
        }
        val before = repo.cache.value
        val snapshot = repo.refresh() ?: return Result.success()
        val now = System.currentTimeMillis()

        if (settings.alertsEnabled && !(snapshot.modelFailed && snapshot.stationsFailed)) {
            val (states, alerts) = evaluateAlerts(repo.cache.value.alerts, snapshot, now)
            repo.saveAlerts(states)
            Notifier.show(applicationContext, snapshot.place.label, alerts)
        }

        // Фоновый совет: только с переключателем, только при большом виджете, не чаще раза в час на телефон.
        val cache = repo.cache.value
        val changed = before.snapshot?.let { adviceSignature(it, now) } != adviceSignature(snapshot, now) ||
            repo.validAdvice(cache, now) == null
        if (settings.widgetAdvice && repo.hasKey() && Widgets.hasLarge(applicationContext) &&
            snapshot.hasFreshData(now) && changed && now - cache.lastBackgroundAdviceAt >= HOUR_MS
        ) {
            repo.markBackgroundAdvice(now)
            runCatching { repo.requestAdvice(background = true) }
        }
        return Result.success()
    }
}
