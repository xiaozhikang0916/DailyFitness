package site.xiaozk.dailyfitness.session.di

import org.koin.core.module.Module
import org.koin.dsl.module
import site.xiaozk.dailyfitness.session.DataStoreSessionStore
import site.xiaozk.dailyfitness.session.SessionStore
import site.xiaozk.dailyfitness.session.WorkoutSessionController
import site.xiaozk.dailyfitness.session.WorkoutSessionControllerImpl
import site.xiaozk.dailyfitness.session.WorkoutSessionNotification

/**
 * Koin graph of the `:session` module.
 *
 * The module-owned definitions stay here (not in `:app`) so the feature keeps its own
 * wiring when it is split into `:session-core` / `:session-android` in Phase 6.
 *
 * [site.xiaozk.dailyfitness.session.WorkoutSessionNavProvider] is a required capability
 * supplied by the host (`platformModule`). Koin resolves bindings at runtime, so a
 * missing binding fails when the controller/service is first resolved instead of at
 * compile time - the notification/service smoke test covers it.
 */
val sessionModule: Module = module {
    single<SessionStore> { DataStoreSessionStore(get()) }

    single { WorkoutSessionControllerImpl(get(), get(), get()) }
    single<WorkoutSessionController> { get<WorkoutSessionControllerImpl>() }

    // Not a singleton under Hilt either: the service holds its own instance.
    factory { WorkoutSessionNotification(get(), get()) }
}
