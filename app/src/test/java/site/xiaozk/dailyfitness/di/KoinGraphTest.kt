package site.xiaozk.dailyfitness.di

import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.Koin
import org.koin.core.annotation.KoinInternalApi
import org.koin.dsl.koinApplication
import site.xiaozk.dailyfitness.aicoach.a2ui.A2uiCapabilityProvider
import site.xiaozk.dailyfitness.aicoach.config.AiCoachConfigProvider
import site.xiaozk.dailyfitness.aicoach.config.aiCoachConfigModule
import site.xiaozk.dailyfitness.aicoach.engine.CoachLocaleProvider
import site.xiaozk.dailyfitness.aicoach.engine.IAiCoach
import site.xiaozk.dailyfitness.aicoach.llm.PlanExecutor
import site.xiaozk.dailyfitness.aicoach.ui.AiCoachViewModel
import site.xiaozk.dailyfitness.aicoach.ui.di.aiCoachUiModule
import site.xiaozk.dailyfitness.database.AppDataBase
import site.xiaozk.dailyfitness.database.di.databaseRepositoriesModule
import site.xiaozk.dailyfitness.export.AndroidExportDirectoryProvider
import site.xiaozk.dailyfitness.page.training.HomeWorkoutPageViewModel
import site.xiaozk.dailyfitness.repository.IAiCoachConfigStore
import site.xiaozk.dailyfitness.repository.IDailyWorkoutRepository
import site.xiaozk.dailyfitness.repository.ISettingRepository
import site.xiaozk.dailyfitness.repository.IUserRepository
import site.xiaozk.dailyfitness.settings.ui.ExportDataViewModel
import site.xiaozk.dailyfitness.settings.ui.ExportDirectoryProvider
import site.xiaozk.dailyfitness.session.SessionStore
import site.xiaozk.dailyfitness.session.WorkoutSessionController
import site.xiaozk.dailyfitness.session.WorkoutSessionNavProvider
import site.xiaozk.dailyfitness.session.WorkoutSessionNotification
import site.xiaozk.dailyfitness.session.di.sessionAndroidModule
import site.xiaozk.dailyfitness.session.di.sessionModule
import site.xiaozk.dailyfitness.settings.di.settingsModule
import site.xiaozk.dailyfitness.settings.ui.di.settingsUiModule

/**
 * Structural guard for the Koin graph.
 *
 * Koin resolves bindings at runtime, so a missing/renamed definition only fails when a
 * screen is opened - the compile-time safety Hilt gave us is gone. This test compensates
 * as far as a JVM test can:
 *
 * - loading every module in one container fails on duplicate types/qualifiers
 *   (`DefinitionOverrideException`), which is the usual symptom of a forgotten
 *   `named(...)` / an accidentally re-registered binding;
 * - the assertions below pin the wiring contract of the entry points that historically
 *   broke or that cross module boundaries.
 *
 * Not covered here (needs a real `Context`/`Room`): the `AppDataBase` builder chain and
 * the parameterized `ViewModel` factories - those are covered by the device smoke matrix
 * in `KOIN_MIGRATION_PLAN.md`.
 */
@OptIn(KoinInternalApi::class)
class KoinGraphTest {

    private val graph = koinApplication {
        modules(
            // Structure-only: no definition is instantiated by this test.
            platformModuleOf { error("Context must not be used while loading the graph") },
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
    }.koin

    @Test
    fun `module graph loads without duplicate definitions`() {
        // Loading happens in the `graph` initializer; reaching this line means it loaded.
        assertTrue(graph.instanceRegistry.instances.isNotEmpty())
    }

    @Test
    fun `platform capabilities are registered`() {
        graph.assertRegistered<android.content.Context>()
        graph.assertRegistered<CoachLocaleProvider>()
        graph.assertRegistered<AndroidExportDirectoryProvider>()
        graph.assertRegistered<ExportDirectoryProvider>()
        graph.assertRegistered<WorkoutSessionNavProvider>()
    }

    @Test
    fun `database and repository bindings are registered`() {
        graph.assertRegistered<AppDataBase>()
        graph.assertRegistered<IUserRepository>()
        graph.assertRegistered<IDailyWorkoutRepository>()
        graph.assertRegistered<androidx.room.RoomDatabase.Builder<AppDataBase>>()
    }

    @Test
    fun `domain bindings are registered`() {
        graph.assertRegistered<ISettingRepository>()
        graph.assertRegistered<IAiCoachConfigStore>()
        graph.assertRegistered<AiCoachConfigProvider>()
        graph.assertRegistered<PlanExecutor>()
        graph.assertRegistered<A2uiCapabilityProvider>()
        graph.assertRegistered<IAiCoach>()
    }

    @Test
    fun `session bindings are registered`() {
        graph.assertRegistered<SessionStore>()
        graph.assertRegistered<WorkoutSessionController>()
        graph.assertRegistered<WorkoutSessionNotification>()
    }

    @Test
    fun `view models are registered`() {
        graph.assertRegistered<HomeWorkoutPageViewModel>()
        graph.assertRegistered<ExportDataViewModel>()
        graph.assertRegistered<AiCoachViewModel>()
    }
}

/**
 * Koin keys definitions as `<binary type name>:<qualifier>:<scope>`, so matching the type
 * prefix keeps the assertion independent of the qualifier/scope formatting. The binary
 * name (not [kotlin.reflect.KClass.qualifiedName]) is used because Koin indexes nested
 * types as `androidx.room.RoomDatabase$Builder`.
 */
@OptIn(KoinInternalApi::class)
private inline fun <reified T : Any> Koin.assertRegistered() {
    val type = T::class.java.name
    assertTrue(
        "No Koin definition registered for $type",
        instanceRegistry.instances.keys.any { it.startsWith(type) },
    )
}
