package site.xiaozk.dailyfitness.page.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import site.xiaozk.dailyfitness.session.WorkoutSessionController

@Composable
actual fun rememberWorkoutSessionLauncher(): WorkoutSessionLauncher {
    val controller = koinInject<WorkoutSessionController>()
    val scope = rememberCoroutineScope()
    return remember(controller, scope) {
        object : WorkoutSessionLauncher {
            override fun startWorkout() {
                scope.launch { controller.start() }
            }
        }
    }
}
