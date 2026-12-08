package site.xiaozk.dailyfitness.nav

import androidx.compose.runtime.compositionLocalOf

/**
 * App-wide snackbar presenter, provided in AppHost.
 * Pages call its non-suspending [AppSnackbarHostState.showSnackbar] directly;
 * the actual display coroutine lives in AppHost and survives page navigation.
 */
val LocalAppSnackbarHostState = compositionLocalOf<AppSnackbarHostState> {
    error("No AppSnackbarHostState provided, make sure AppHost wraps the content with LocalAppSnackbarHostState")
}


/** Whether the AI Coach tab/page is available on this platform. */
val LocalShowAiCoach = compositionLocalOf { true }
