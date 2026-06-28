package fs.cty.aphrodite

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.google.crypto.tink.aead.AeadConfig
import fs.cty.aphrodite.core.di.NetworkModule
import fs.cty.aphrodite.core.di.UtilModule
import fs.cty.aphrodite.core.di.navigationModule
import io.kotzilla.generated.monitoring
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.annotation.KoinApplication
import org.koin.core.logger.Level
import org.koin.plugin.module.dsl.startKoin

@KoinApplication(modules = [UtilModule::class, NetworkModule::class])
class AphroditeApp : Application() {
    override fun onCreate() {
        super.onCreate()

        AeadConfig.register()

        createNotificationChannels()
        startKoin<AphroditeApp> {
            androidContext(this@AphroditeApp)
            androidLogger(Level.DEBUG)
            monitoring()

            modules(navigationModule/*, viewModelModule*/)
        }
    }

    private fun createNotificationChannels() {
        NotificationManagerCompat.from(this)
            .createNotificationChannels(Channels.all(this))
    }

    object Channels {
        const val UPDATES = "counter_channel"

        val all: (Context) -> List<NotificationChannel> = { context ->
            listOf(
                NotificationChannel(
                    UPDATES,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_description)
                }
            )
        }
    }
}