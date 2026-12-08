package site.xiaozk.dailyfitness.page.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import site.xiaozk.dailyfitness.settings.ui.resources.Res as SettingsUiRes
import site.xiaozk.dailyfitness.settings.ui.resources.ai_settings_title
import site.xiaozk.dailyfitness.settings.ui.ai.AiCoachSettingsContent
import site.xiaozk.dailyfitness.settings.ui.ai.AiCoachSettingsViewModel
import site.xiaozk.dailyfitness.widget.SubPageScaffold

/**
 * App-side shell of the AI Coach settings page: owns the app's [SubPageScaffold]
 * (top bar + back button) and hosts the `:settings-ui` ViewModel, while the form
 * itself is rendered by [AiCoachSettingsContent].
 */
@Composable
fun AiCoachSettingsPage(onBack: () -> Unit) {
    val viewModel: AiCoachSettingsViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    SubPageScaffold(
        title = stringResource(SettingsUiRes.string.ai_settings_title),
        onBack = onBack,
    ) { scaffold ->
        AiCoachSettingsContent(
            state = state,
            contentPadding = scaffold.padding,
            onApiKeyChange = viewModel::onApiKeyChange,
            onModelChange = viewModel::onModelChange,
            onBaseUrlChange = viewModel::onBaseUrlChange,
            onTimeoutChange = viewModel::onTimeoutChange,
            onSave = viewModel::save,
        )
    }
}
