package site.xiaozk.dailyfitness.settings.di

import org.koin.core.module.Module
import org.koin.dsl.module
import site.xiaozk.dailyfitness.repository.ISettingRepository
import site.xiaozk.dailyfitness.settings.FitnessSettings

/**
 * Koin graph of the `:settings` domain module.
 *
 * `FitnessSettings` is a pure façade over the `:repository` interfaces, so the
 * definition is identical on Android and iOS and lives next to the class instead of
 * in the host. The host keeps only what needs platform APIs (DataStore files, file
 * pickers, HTTP transports).
 */
val settingsModule: Module = module {
    single<ISettingRepository> {
        FitnessSettings(
            userRepo = get(),
            dailyWorkoutRepo = get(),
            personDataRepo = get(),
            trainRepo = get(),
        )
    }
}
