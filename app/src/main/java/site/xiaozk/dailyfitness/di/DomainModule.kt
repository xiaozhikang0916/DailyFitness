package site.xiaozk.dailyfitness.di

import org.koin.core.module.Module
import org.koin.dsl.module
import site.xiaozk.dailyfitness.aicoach.engine.AiCoachEngine
import site.xiaozk.dailyfitness.aicoach.engine.IAiCoach
import site.xiaozk.dailyfitness.aicoach.llm.KoogPlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.LlmSessionFactory
import site.xiaozk.dailyfitness.aicoach.llm.PlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.RealLlmSessionFactory

/**
 * Android-only remainder of the KMP domain graph.
 *
 * The platform-free parts moved to their owning modules when the iOS graph was added:
 * `ISettingRepository` -> `:settings` (`settingsModule`), the AI Coach config store and
 * provider -> `:ai-coach` (`aiCoachConfigModule`). What stays here needs an Android host:
 * the Koog HTTP transport (wired in [platformModule]) and [AiCoachEngine], which depends
 * on `A2uiCapabilityProvider` from the Android-only `:ai-coach-ui`.
 *
 * iOS ships without the AI Coach, so it loads `aiCoachConfigModule` and skips this module.
 */
val domainModule: Module = module {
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
