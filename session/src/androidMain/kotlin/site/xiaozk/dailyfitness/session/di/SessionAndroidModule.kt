package site.xiaozk.dailyfitness.session.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.session.WorkoutSessionNotification
import site.xiaozk.dailyfitness.session.sessionDataStore

/** Android-only session wiring: Context-backed DataStore and notification factory. */
val sessionAndroidModule: Module = module {
    single<DataStore<Preferences>>(named(SESSION_DATA_STORE)) {
        get<Context>().sessionDataStore
    }

    // Not a singleton: the service holds its own instance.
    factory { WorkoutSessionNotification(get(), get()) }
}
