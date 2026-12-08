package site.xiaozk.dailyfitness.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.aicoach.config.AI_COACH_DATA_STORE
import site.xiaozk.dailyfitness.aicoach.config.createAiCoachConfigDataStore
import site.xiaozk.dailyfitness.aicoach.config.defaultAiCoachConfigDataStore
import site.xiaozk.dailyfitness.export.IosExportDirectoryProvider
import site.xiaozk.dailyfitness.nav.NavIntentBus
import site.xiaozk.dailyfitness.settings.ui.ExportDirectoryProvider

/**
 * iOS counterpart of `:app`'s `platformModule`: every capability that needs a platform
 * API and is therefore not owned by a KMP module.
 *
 * Android gets these from a `Context`; on iOS the equivalents are Application Support
 * files, the Documents directory and plain objects. Everything that does not need a
 * platform API (repositories, settings facade, AI Coach config store, session store,
 * ViewModels) comes from the module-owned graphs instead, so the two platforms only
 * differ in this file, `IosDatabaseModule`, and the Android service/notification bits.
 *
 * Notably absent: `WorkoutSessionNavProvider` / Koog HTTP / `CoachLocaleProvider`. The
 * first exists only for Android notification `PendingIntent`s, the other two only for the
 * AI Coach engine, which iOS does not ship.
 *
 * @param dataStoreDirectory when non-null the AI Coach preferences go to that directory
 *   instead of the process-wide Application Support store. UI tests use a temporary
 *   directory so each case starts from empty preferences and runs in parallel-safe isolation.
 */
fun iosPlatformModule(dataStoreDirectory: String? = null): Module = module {
    single<DataStore<Preferences>>(named(AI_COACH_DATA_STORE)) {
        if (dataStoreDirectory == null) {
            defaultAiCoachConfigDataStore()
        } else {
            createAiCoachConfigDataStore(dataStoreDirectory)
        }
    }

    single { NavIntentBus() }

    single { IosExportDirectoryProvider() }
    single<ExportDirectoryProvider> { get<IosExportDirectoryProvider>() }
}
