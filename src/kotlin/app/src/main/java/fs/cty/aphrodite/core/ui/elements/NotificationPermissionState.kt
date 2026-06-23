package fs.cty.aphrodite.core.ui.elements

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

sealed interface NotificationPermissionStatus {
    data object Granted : NotificationPermissionStatus
    data object Denied : NotificationPermissionStatus
    data object PermanentlyDenied : NotificationPermissionStatus
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberNotificationPermissionState(): NotificationPermissionStatus {
    val context = LocalContext.current
    val notificationManager = NotificationManagerCompat.from(context)
    val lifecycleOwner = LocalLifecycleOwner.current

    var status by remember {
        mutableStateOf(resolveStatus(notificationManager, null))
    }

    val permissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) { granted ->
            status = resolveStatus(notificationManager, granted)
        }
    } else null

    LaunchedEffect(Unit) {
        permissionState?.let {
            if (!it.status.isGranted) it.launchPermissionRequest()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = resolveStatus(notificationManager, null)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return status
}

private fun resolveStatus(
    manager: NotificationManagerCompat,
    lastRequestResult: Boolean?
): NotificationPermissionStatus {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return NotificationPermissionStatus.Granted
    }
    return when {
        manager.areNotificationsEnabled() -> NotificationPermissionStatus.Granted
        lastRequestResult == false -> NotificationPermissionStatus.PermanentlyDenied
        else -> NotificationPermissionStatus.Denied
    }
}