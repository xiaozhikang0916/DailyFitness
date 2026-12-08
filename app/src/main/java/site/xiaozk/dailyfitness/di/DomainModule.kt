package site.xiaozk.dailyfitness.di

import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.aicoach.config.AiCoachConfigProvider
import site.xiaozk.dailyfitness.aicoach.config.DataStoreAiCoachConfigStore
import site.xiaozk.dailyfitness.aicoach.engine.AiCoachEngine
import site.xiaozk.dailyfitness.aicoach.engine.IAiCoach
import site.xiaozk.dailyfitness.aicoach.llm.KoogPlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.LlmSessionFactory
import site.xiaozk.dailyfitness.aicoach.llm.PlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.RealLlmSessionFactory
import site.xiaozk.dailyfitness.repository.IAiCoachConfigStore
import site.xiaozk.dailyfitness.repository.ISettingRepository
import site.xiaozk.dailyfitness.settings.FitnessSettings

/**
 * Domain graph of the KMP `:repository` / `:settings` / `:ai-coach` modules.
 *
 * Those modules are compiled for iOS too, so their `commonMain` carries no
 * `javax.inject` / Hilt annotations; the Android host constructs the objects here.
 * This replaces the temporary Hilt `DomainBindingsModule`.
 *
 * Note that `IAiCoach` needs `A2uiCapabilityProvider`, which is contributed by
 * `:ai-coach-ui` (`aiCoachUiModule`). iOS ships without the AI Coach, so the future iOS
 * graph must register the domain module without that UI module and provide a stub.
 */
val domainModule: Module = module {
    single<ISettingRepository> {
        FitnessSettings(
            userRepo = get(),
            dailyWorkoutRepo = get(),
            personDataRepo = get(),
            trainRepo = get(),
        )
    }

    single<IAiCoachConfigStore> {
        DataStoreAiCoachConfigStore(get(named(AI_COACH_DATA_STORE)))
    }
    single { AiCoachConfigProvider(get()) }

    single<LlmSessionFactory> { RealLlmSessionFactory(get()) }
    single<PlanExecutor> {
        KoogPlanExecutor(
            configProvider = get(),
            sessionFactory = get(),
        )
    }
    single<IAiCoach> {
        AiCoachEngine(
            configProvider = get(),
            userRepository = get(),
            workoutRepository = get(),
            trainRepository = get(),
            planExecutor = get(),
            coachLocaleProvider = get(),
            a2uiCapabilityProvider = get(),
        )
    }
}
