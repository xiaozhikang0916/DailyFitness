package site.xiaozk.dailyfitness.aicoach.ui.di

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import site.xiaozk.dailyfitness.aicoach.a2ui.A2uiCapabilityProvider
import site.xiaozk.dailyfitness.aicoach.ui.AiCoachStateMachine
import site.xiaozk.dailyfitness.aicoach.ui.AiCoachViewModel
import site.xiaozk.dailyfitness.aicoach.ui.a2ui.DailyFitnessA2uiCapabilityProvider

/**
 * Koin graph of the `:ai-coach-ui` module.
 *
 * The A2UI capability is contributed here because the catalog (and therefore the prompt
 * schema the domain layer sends to the LLM) is a UI concern; `:ai-coach` only sees the
 * [A2uiCapabilityProvider] contract. iOS ships without the AI Coach, so this module is
 * simply not part of the iOS graph.
 */
val aiCoachUiModule: Module = module {
    single { DailyFitnessA2uiCapabilityProvider() }
    single<A2uiCapabilityProvider> { get<DailyFitnessA2uiCapabilityProvider>() }

    // The state machine is a stateless factory; a new instance per ViewModel matches the
    // previous unscoped @Inject binding.
    factory { AiCoachStateMachine(get(), get(), get(), get()) }
    viewModel { AiCoachViewModel(get()) }
}
