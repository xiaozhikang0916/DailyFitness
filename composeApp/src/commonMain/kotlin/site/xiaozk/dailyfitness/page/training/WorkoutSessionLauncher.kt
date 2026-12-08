package site.xiaozk.dailyfitness.page.training

import androidx.compose.runtime.Composable

/** Platform action that starts a workout session (notification service on Android). */
interface WorkoutSessionLauncher {
    fun startWorkout()
}

@Composable
expect fun rememberWorkoutSessionLauncher(): WorkoutSessionLauncher
