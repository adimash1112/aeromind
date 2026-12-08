package kz.aeromind

import android.app.Application
import kz.aeromind.data.AirGradientProvider
import kz.aeromind.data.DeepSeekProvider
import kz.aeromind.data.Locator
import kz.aeromind.data.OpenMeteoProvider
import kz.aeromind.data.SecretStore
import kz.aeromind.data.Storage
import kz.aeromind.work.Notifier
import kz.aeromind.work.Scheduler

class AeroApp : Application() {
    lateinit var repo: AirRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val storage = Storage(this)
        repo = AirRepository(
            context = this,
            storage = storage,
            secrets = SecretStore(this),
            locator = Locator(this),
            model = OpenMeteoProvider(),
            stations = AirGradientProvider(storage.stationCacheFile),
            llm = DeepSeekProvider(),
        )
        Notifier.createChannel(this)
        Scheduler.apply(this, storage.settings())
    }
}

val android.content.Context.repo: AirRepository get() = (applicationContext as AeroApp).repo
