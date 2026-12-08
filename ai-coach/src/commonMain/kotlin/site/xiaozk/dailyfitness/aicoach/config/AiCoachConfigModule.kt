package site.xiaozk.dailyfitness.aicoach.config

import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.repository.IAiCoachConfigStore

/**
 * Qualifier of the AI Coach config preferences store.
 *
 * Lives in `commonMain` because both hosts contribute the store under this name
 * (`:app` from a `Context`, the iOS graph from Application Support) while the binding
 * below consumes it.
 */
const val AI_COACH_DATA_STORE = "aiCoachConfig"

/**
 * Platform-free half of the AI Coach graph: the config store seam and its facade.
 *
 * Deliberately excludes the engine/LLM definitions - those need an HTTP transport and
 * (on Android) the A2UI capability provider, so they stay in the `:app` domain graph.
 * This module alone is enough for the shared AI settings screen.
 */
val aiCoachConfigModule: Module = module {
    single<IAiCoachConfigStore> {
        DataStoreAiCoachConfigStore(get(named(AI_COACH_DATA_STORE)))
    }
    single { AiCoachConfigProvider(get()) }
}
