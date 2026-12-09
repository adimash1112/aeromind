package kz.aeromind.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kz.aeromind.repo
import kz.aeromind.widget.Widgets

/** Кнопка «Проверить заново» на виджете: новый замер и, если есть ключ, свежий совет. */
class RecheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val repo = applicationContext.repo
        try {
            val settings = repo.settings.value
            if (settings.backgroundLocation && settings.manualDistrict == null && repo.locator.hasBackground()) {
                repo.locate()
            }
            val snapshot = repo.refresh()
            if (snapshot != null && repo.hasKey() && snapshot.hasFreshData(System.currentTimeMillis())) {
                // Если ситуация не изменилась, вернётся уже готовый совет без нового запроса.
                runCatching { repo.requestAdvice() }
            }
        } finally {
            Widgets.finishRecheck(applicationContext)
        }
        return Result.success()
    }

    companion object {
        private const val NAME = "widget-recheck"

        fun start(context: Context) {
            WorkManager.getInstance(context)
                .enqueueUniqueWork(NAME, ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<RecheckWorker>().build())
        }
    }
}
