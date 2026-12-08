package site.xiaozk.dailyfitness.settings.ui.di

import kotlin.time.Clock
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import site.xiaozk.dailyfitness.settings.ui.ExportDataViewModel
import site.xiaozk.dailyfitness.settings.ui.ai.AiCoachSettingsViewModel

/**
 * Koin graph of the `:settings-ui` module.
 *
 * Definitions live with the ViewModels they build, so the module stays self-contained
 * when it moves to Compose Multiplatform in Phase 5. The platform seam
 * (`ExportDirectoryProvider`) is contributed by `:app` and resolved by type.
 */
val settingsUiModule: Module = module {
    // Kept behind DI so tests can substitute a fixed Clock and assert the exact export
    // file name.
    single<Clock> { Clock.System }

    viewModel { ExportDataViewModel(get(), get(), get()) }
    viewModel { AiCoachSettingsViewModel(get()) }
}
