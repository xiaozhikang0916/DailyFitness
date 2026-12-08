package site.xiaozk.dailyfitness.session.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.session.DataStoreSessionStore
import site.xiaozk.dailyfitness.session.SessionStore
import site.xiaozk.dailyfitness.session.WorkoutSessionController
import site.xiaozk.dailyfitness.session.WorkoutSessionControllerImpl

/** Qualifier of the session preferences store. */
const val SESSION_DATA_STORE = "sessionDataStore"

/**
 * Platform-independent Koin graph of `:session`.
 *
 * Platform modules contribute the [DataStore] and the Android notification wiring.
 */
val sessionModule: Module = module {
    single<SessionStore> {
        DataStoreSessionStore(get<DataStore<Preferences>>(named(SESSION_DATA_STORE)))
    }

    single { WorkoutSessionControllerImpl(get(), get(), get()) }
    single<WorkoutSessionController> { get<WorkoutSessionControllerImpl>() }
}
