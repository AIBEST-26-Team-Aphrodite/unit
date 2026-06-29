package fs.cty.aphrodite.core.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import fs.cty.aphrodite.R
import org.koin.core.annotation.Single

interface NotificationService {
    fun showBasicNotification(
        id: Int,
        channelId: String,
        title: String,
        body: String,
        pendingIntent: PendingIntent? = null
    ): Result<Unit>

    fun dismiss(id: Int)
    fun dismissAll()
}

@Single
class NotificationServiceImpl(
    private val context: Context
) : NotificationService {
    private val manager = NotificationManagerCompat.from(context)

    fun areNotificationsEnabled() = manager.areNotificationsEnabled()

    // TODO: decide how to handle failure when showing notifications
    // currently, I do it like I would in Zig - try and if it fails, return a failure
    // eventually, I might change it to use a sealed interface or something of this nature, but only if the failure surface grows
    @SuppressLint("MissingPermission")
    override fun showBasicNotification(
        id: Int,
        channelId: String,
        title: String,
        body: String,
        pendingIntent: PendingIntent?
    ): Result<Unit> {
        if (!areNotificationsEnabled()) { // the insanely cool requirement to suppress the linter because custom validation
            return Result.failure(SecurityException("Notifications are disabled"))
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setSmallIcon(R.drawable.ic_round_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .apply { pendingIntent?.let { setContentIntent(it) } }
            .build()

        manager.notify(id, notification)

        return Result.success(Unit)
    }

    override fun dismiss(id: Int) = manager.cancel(id)

    override fun dismissAll() = manager.cancelAll()
}