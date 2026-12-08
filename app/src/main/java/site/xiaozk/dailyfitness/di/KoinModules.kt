package site.xiaozk.dailyfitness.di

import android.app.Application
import org.koin.core.module.Module
import site.xiaozk.dailyfitness.aicoach.config.aiCoachConfigModule
import site.xiaozk.dailyfitness.aicoach.ui.di.aiCoachUiModule
import site.xiaozk.dailyfitness.database.di.databaseRepositoriesModule
import site.xiaozk.dailyfitness.session.di.sessionAndroidModule
import site.xiaozk.dailyfitness.session.di.sessionModule
import site.xiaozk.dailyfitness.settings.di.settingsModule
import site.xiaozk.dailyfitness.settings.ui.di.settingsUiModule

/**
 * The Android DI graph, assembled once at [site.xiaozk.dailyfitness.FitnessApplication]
 * startup.
 *
 * Module ownership mirrors the migration target of the KMP work: feature modules declare
 * their own Koin definitions (`sessionModule`, `settingsUiModule`, `aiCoachUiModule`) and
 * this file only aggregates them plus the host-owned graphs (platform capabilities,
 * database, domain objects, app ViewModels). Keeping the list in one place makes "release
 * never loads debug modules" auditable.
 *
 * Debug additions are appended by `extraModules()` in the application class, not here.
 */
fun appModules(application: Application): List<Module> = listOf(
    platformModule(application),
    databaseModule,
    databaseRepositoriesModule,
    settingsModule,
    aiCoachConfigModule,
    domainModule,
    appViewModelModule,
    sessionModule,
    sessionAndroidModule,
    settingsUiModule,
    aiCoachUiModule,
)
