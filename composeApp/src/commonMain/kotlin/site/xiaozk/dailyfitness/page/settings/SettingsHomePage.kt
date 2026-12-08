package site.xiaozk.dailyfitness.page.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import site.xiaozk.dailyfitness.nav.LocalAppSnackbarHostState
import site.xiaozk.dailyfitness.settings.ui.SettingsHomeContent
import site.xiaozk.dailyfitness.widget.AppBottomBar
import site.xiaozk.dailyfitness.resources.*
import site.xiaozk.dailyfitness.nav.HomeTab

/**
 * App-side shell of the Settings bottom tab.
 *
 * The app owns the scaffold (top bar / bottom navigation) and navigation, while the
 * entry list itself is rendered by `:settings-ui` ([SettingsHomeContent]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHomePage(
    onTabSelected: (HomeTab) -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenExportData: () -> Unit,
) {
    val appSnackbarHostState = LocalAppSnackbarHostState.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.bottom_nav_title_settings),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                },
            )
        },
        bottomBar = {
            AppBottomBar(currentTab = HomeTab.SETTINGS, onTabSelected = onTabSelected)
        },
        snackbarHost = {
            SnackbarHost(appSnackbarHostState.snackbarHostState)
        },
    ) { innerPadding ->
        SettingsHomeContent(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 12.dp,
            ),
            onOpenAiSettings = onOpenAiSettings,
            onOpenExportData = onOpenExportData,
        )
    }
}
