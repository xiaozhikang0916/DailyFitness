package site.xiaozk.dailyfitness.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import org.koin.core.Koin
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController
import site.xiaozk.dailyfitness.AppHost
import site.xiaozk.dailyfitness.di.KoinIosLogger
import site.xiaozk.dailyfitness.di.iosModules
import site.xiaozk.dailyfitness.nav.NavIntentBus

/** The container started by the first [MainViewController] call. */
private var koin: Koin? = null

/**
 * iOS entry point called from `ComposeView.swift`.
 *
 * The Koin graph is started here, once, mirroring `FitnessApplication.onCreate()` on
 * Android, and then the very same `AppHost` the Android host renders is mounted with
 * `showAiCoach = false` (iOS ships without the AI Coach / A2UI).
 *
 * The container is cached instead of read back from Koin's global context so a repeated
 * call (scene re-creation) cannot fail on "Koin already started".
 */
fun MainViewController(): UIViewController {
    val container = koin ?: startKoin {
        logger(KoinIosLogger())
        modules(iosModules())
    }.koin.also { koin = it }

    val navIntentBus = container.get<NavIntentBus>()

    return ComposeUIViewController {
        AppHost(
            navIntentBus = navIntentBus,
            showAiCoach = false,
        )
    }
}
