package site.xiaozk.dailyfitness.di

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import site.xiaozk.dailyfitness.aicoach.config.AiCoachConfigProvider
import site.xiaozk.dailyfitness.database.AppDataBase
import site.xiaozk.dailyfitness.page.training.HomeWorkoutPageViewModel
import site.xiaozk.dailyfitness.repository.IAiCoachConfigStore
import site.xiaozk.dailyfitness.repository.IDailyWorkoutRepository
import site.xiaozk.dailyfitness.repository.IPersonDailyRepository
import site.xiaozk.dailyfitness.repository.ISettingRepository
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.IUserRepository
import site.xiaozk.dailyfitness.session.SessionStore
import site.xiaozk.dailyfitness.session.WorkoutSessionController
import site.xiaozk.dailyfitness.settings.ui.ExportDirectoryProvider

/**
 * Runtime guard for the iOS Koin graph.
 *
 * `:app` already has `KoinGraphTest`, but that one loads the *Android* graph on the JVM
 * and never instantiates anything: it cannot catch an iOS-only gap (a missing DataStore,
 * a repository binding that was left in `:app`, a database that fails to open on iOS).
 * This test starts [iosModules] on the real iOS runtime and resolves the definitions the
 * shared UI needs at startup, so a broken graph fails in CI instead of on the first
 * screen that happens to be opened.
 *
 * ViewModels with route parameters are intentionally not resolved here: their argument
 * wiring is already covered by `KoinGraphTest` (structure) and the Android smoke tests.
 */
class IosKoinGraphTest {

    private lateinit var koin: Koin

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    private fun startGraph(): Koin {
        koin = startKoin { modules(iosModules()) }.koin
        return koin
    }

    @Test
    fun `platform capabilities resolve`() {
        val graph = startGraph()

        assertNotNull(graph.get<ExportDirectoryProvider>())
        assertNotNull(graph.get<site.xiaozk.dailyfitness.nav.NavIntentBus>())
    }

    @Test
    fun `database and domain facades resolve`() {
        val graph = startGraph()

        // Opening AppDataBase on iOS exercises BundledSQLiteDriver + AppDatabaseConstructor.
        assertNotNull(graph.get<AppDataBase>())
        assertNotNull(graph.get<IUserRepository>())
        assertNotNull(graph.get<IDailyWorkoutRepository>())
        assertNotNull(graph.get<IPersonDailyRepository>())
        assertNotNull(graph.get<ITrainActionRepository>())
        assertNotNull(graph.get<ISettingRepository>())
        // The shared AI settings screen resolves the config store even without the engine.
        assertNotNull(graph.get<IAiCoachConfigStore>())
        assertNotNull(graph.get<AiCoachConfigProvider>())
    }

    @Test
    fun `session and app view models resolve`() {
        val graph = startGraph()

        assertNotNull(graph.get<SessionStore>())
        assertNotNull(graph.get<WorkoutSessionController>())
        assertNotNull(graph.get<HomeWorkoutPageViewModel>())
    }
}
