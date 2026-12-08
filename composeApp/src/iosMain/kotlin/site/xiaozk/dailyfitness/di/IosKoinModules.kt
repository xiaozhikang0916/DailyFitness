package site.xiaozk.dailyfitness.di

import org.koin.core.module.Module
import site.xiaozk.dailyfitness.aicoach.config.aiCoachConfigModule
import site.xiaozk.dailyfitness.database.di.databaseRepositoriesModule
import site.xiaozk.dailyfitness.session.di.sessionIosModule
import site.xiaozk.dailyfitness.session.di.sessionModule
import site.xiaozk.dailyfitness.settings.di.settingsModule
import site.xiaozk.dailyfitness.settings.ui.di.settingsUiModule

/**
 * The iOS DI graph, the counterpart of `:app`'s `appModules()`.
 *
 * Differences from Android are the platform modules (`iosPlatformModule`,
 * `iosDatabaseModule`) and everything that only exists for Android features:
 * - `sessionAndroidModule` (foreground service + notification) -> `sessionIosModule`
 * - `domainModule` (AI Coach engine + Koog transport) -> not loaded; iOS keeps only
 *   `aiCoachConfigModule` so the shared AI settings screen still resolves its store
 * - `aiCoachUiModule` (A2UI, Android-only) -> not loaded
 *
 * Keep this list and `appModules()` in sync when a feature module gains definitions.
 *
 * @param databasePath database file; tests pass a temporary path.
 * @param dataStoreDirectory directory for the preferences stores; tests pass a temporary
 *   directory. `null` keeps the production process-wide stores.
 */
fun iosModules(
    databasePath: String = appDatabasePath(),
    dataStoreDirectory: String? = null,
): List<Module> = listOf(
    iosPlatformModule(dataStoreDirectory),
    iosDatabaseModule(databasePath),
    databaseRepositoriesModule,
    settingsModule,
    aiCoachConfigModule,
    appViewModelModule,
    sessionModule,
    sessionIosModule(dataStoreDirectory),
    settingsUiModule,
)
