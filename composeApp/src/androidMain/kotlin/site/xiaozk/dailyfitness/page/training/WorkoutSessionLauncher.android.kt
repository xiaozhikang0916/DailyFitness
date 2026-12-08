package site.xiaozk.dailyfitness.page.training

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import site.xiaozk.dailyfitness.nav.LocalAppSnackbarHostState
import site.xiaozk.dailyfitness.nav.NotificationPermissionDeniedSnackbar
import site.xiaozk.dailyfitness.session.SessionIntents
import site.xiaozk.dailyfitness.session.WorkoutSessionService

@Composable
actual fun rememberWorkoutSessionLauncher(): WorkoutSessionLauncher {
    val context = LocalContext.current
    val snackbarHostState = LocalAppSnackbarHostState.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startSessionService(context)
        } else {
            snackbarHostState.showSnackbar(NotificationPermissionDeniedSnackbar)
        }
    }

    return remember(context, permissionLauncher, snackbarHostState) {
        object : WorkoutSessionLauncher {
            override fun startWorkout() {
                if (needsNotificationPermission(context) && !hasNotificationPermission(context)) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    startSessionService(context)
                }
            }
        }
    }
}

private fun needsNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

private fun hasNotificationPermission(context: Context): Boolean =
    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

private fun startSessionService(context: Context) {
    val intent = Intent(context, WorkoutSessionService::class.java)
        .setAction(SessionIntents.ACTION_START)
    ContextCompat.startForegroundService(context, intent)
}
