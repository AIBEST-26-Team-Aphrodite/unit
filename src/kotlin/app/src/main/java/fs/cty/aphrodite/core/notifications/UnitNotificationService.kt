package fs.cty.aphrodite.core.notifications

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import fs.cty.aphrodite.AphroditeApp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.NotificationDTO
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.EOFException
import kotlin.time.Duration.Companion.milliseconds

class UnitNotificationService : Service(), KoinComponent {
    private val httpClient: HttpClient by inject()
    private val json: Json by inject()
    private val notificationService: NotificationService by inject()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private val TAG = this::class.simpleName
        private const val FOREGROUND_NOTIFICATION_ID = 1
        private const val WSS_URL = "wss://unit.ate6.org/notificater/ws"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                FOREGROUND_NOTIFICATION_ID,
                buildForegroundNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
            )
        } else {
            startForeground(FOREGROUND_NOTIFICATION_ID, buildForegroundNotification())
        }
        serviceScope.launch { connectAndListen() }
        return START_STICKY
    }

    private suspend fun connectAndListen() {
        var backoffMs = 2_000L
        while (currentCoroutineContext().isActive) {
            try {
                httpClient.webSocket(WSS_URL) {
                    backoffMs = 2_000L
                    for (frame in incoming) {
                        if (frame is Frame.Text) handleMessage(frame.readText())
                    }
                }
            } catch (_: EOFException) {
                Log.d(TAG, "Server closed connection, reconnecting immediately")
                continue // tuff closure
            } catch (e: Exception) {
                Log.w(TAG, "WebSocket error, retrying in ${backoffMs}ms", e)
                delay(backoffMs.milliseconds)
                backoffMs = (backoffMs * 2).coerceAtMost(60_000L)
            }
        }
    }

    // TODO can't make events in the past
    private fun handleMessage(raw: String) = runCatching {
        json.decodeFromString<NotificationDTO>(raw)
    }.onSuccess { response ->
        handleNotification(response)
    }.onFailure { e ->
        Log.e(TAG, "Failed to parse raw message: $raw", e)
    }

    private fun handleNotification(notification: NotificationDTO) = when (notification) {
        is NotificationDTO.RegistrationConfirmed -> notificationService.showBasicNotification(
            id = System.currentTimeMillis().toInt(),
            channelId = AphroditeApp.Channels.UPDATES,
            title = getString(R.string.registration_confirmed),
            body = notification.message
        )

        is NotificationDTO.EventCancelled -> notificationService.showBasicNotification(
            id = System.currentTimeMillis().toInt(),
            channelId = AphroditeApp.Channels.UPDATES,
            title = getString(R.string.event_cancelled),
            body = notification.message
        )
    }

    private fun buildForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, AphroditeApp.Channels.UPDATES)
            .setSmallIcon(R.drawable.ic_round_notification)
            .setContentTitle(getString(R.string.foreground_notification_friendly_message))
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
