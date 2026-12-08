package site.xiaozk.dailyfitness.page.aicoach

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.activity.compose.LocalActivity
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModelStoreOwner
import site.xiaozk.dailyfitness.aicoach.ui.AiCoachPageContent
import site.xiaozk.dailyfitness.aicoach.ui.AiCoachViewModel
import site.xiaozk.dailyfitness.nav.LocalAppSnackbarHostState
import site.xiaozk.dailyfitness.widget.AppBottomBar
import site.xiaozk.dailyfitness.resources.*
import site.xiaozk.dailyfitness.nav.HomeTab
import site.xiaozk.dailyfitness.aicoach.engine.CoachSuggestion

/**
 * App-side shell of the AI Coach bottom tab: top bar + bottom navigation (the
 * app owns these widgets). All AI UI comes from :ai-coach-ui via
 * [AiCoachPageContent]; this file is pure glue.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachHomePage(
    onTabSelected: (HomeTab) -> Unit,
    onOpenSettings: () -> Unit,
    onAdoptSuggestion: (CoachSuggestion) -> Unit,
) {
    // Activity-scoped so the in-memory conversation survives bottom-tab switches
    // (switching tabs clears the nav back stack and its entry-scoped ViewModels).
    val activityOwner = LocalActivity.current as? ViewModelStoreOwner
    val viewModel: AiCoachViewModel = if (activityOwner != null) {
        koinViewModel(viewModelStoreOwner = activityOwner)
    } else {
        koinViewModel()
    }
    val state by viewModel.state.collectAsState()
    val a2uiSurfaces by viewModel.a2uiSurfaces.collectAsState()
    // Adopting from an agent-authored surface is an event: navigate once, never replay it.
    LaunchedEffect(viewModel) {
        viewModel.adoptRequests.collect(onAdoptSuggestion)
    }
    val appSnackbarHostState = LocalAppSnackbarHostState.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.bottom_nav_title_ai),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            AppBottomBar(currentTab = HomeTab.AI_COACH, onTabSelected = onTabSelected)
        },
        snackbarHost = {
            SnackbarHost(appSnackbarHostState.snackbarHostState)
        },
    ) { innerPadding ->
        AiCoachPageContent(
            state = state,
            a2uiSurfaces = a2uiSurfaces,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 12.dp,
            ),
            onRefresh = viewModel::refresh,
            onCancel = viewModel::cancel,
            onOpenSettings = onOpenSettings,
            onAdoptSuggestion = onAdoptSuggestion,
        )
    }
}
