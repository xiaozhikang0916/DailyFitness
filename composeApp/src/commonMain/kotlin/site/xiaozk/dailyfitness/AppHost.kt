package site.xiaozk.dailyfitness

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.getString
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import site.xiaozk.dailyfitness.nav.AddBodyDetail
import site.xiaozk.dailyfitness.nav.AddTrainAction
import site.xiaozk.dailyfitness.nav.AddWorkoutAction
import site.xiaozk.dailyfitness.nav.AiCoachSettings
import site.xiaozk.dailyfitness.nav.AppSnackbarHostState
import site.xiaozk.dailyfitness.nav.ExportData
import site.xiaozk.dailyfitness.nav.HomeBody
import site.xiaozk.dailyfitness.nav.HomeSettings
import site.xiaozk.dailyfitness.nav.HomeTrainPart
import site.xiaozk.dailyfitness.nav.HomeTraining
import site.xiaozk.dailyfitness.nav.HomeAiCoach
import site.xiaozk.dailyfitness.nav.HomeTab
import site.xiaozk.dailyfitness.nav.LocalAppSnackbarHostState
import site.xiaozk.dailyfitness.nav.LocalShowAiCoach
import site.xiaozk.dailyfitness.nav.NavIntentBus
import site.xiaozk.dailyfitness.nav.NavKeySerializersModule
import site.xiaozk.dailyfitness.nav.TrainActionDetail
import site.xiaozk.dailyfitness.nav.TrainDay
import site.xiaozk.dailyfitness.nav.TrainPartDetail
import site.xiaozk.dailyfitness.nav.WorkoutMonth
import site.xiaozk.dailyfitness.nav.sessionActionToNavKey
import site.xiaozk.dailyfitness.session.SessionIntents
import site.xiaozk.dailyfitness.aicoach.engine.CoachSuggestion
import site.xiaozk.dailyfitness.page.action.TrainActionPage
import site.xiaozk.dailyfitness.page.action.TrainPartPage
import site.xiaozk.dailyfitness.page.action.TrainStaticPage
import site.xiaozk.dailyfitness.page.action.parts.AddTrainActionPage
import site.xiaozk.dailyfitness.page.body.BodyDetailPage
import site.xiaozk.dailyfitness.page.body.add.AddDailyBodyDetail
import site.xiaozk.dailyfitness.page.training.HomeWorkoutPage
import site.xiaozk.dailyfitness.page.training.TrainingDayDetailPage
import site.xiaozk.dailyfitness.page.training.WorkoutMonthlyPage
import site.xiaozk.dailyfitness.page.training.add.AddDailyWorkoutAction
import site.xiaozk.dailyfitness.page.settings.AiCoachSettingsPage
import site.xiaozk.dailyfitness.page.settings.ExportDataPage
import site.xiaozk.dailyfitness.page.settings.SettingsHomePage
import site.xiaozk.dailyfitness.theme.DailyFitnessTheme
import kotlinx.datetime.YearMonth

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/26
 */

/**
 * Root compose call site of the app,
 * called in MainActivity.
 *
 * Only hosts the NavDisplay, each page brings its own top bar / bottom bar / fab
 * via its own Scaffold. The NavBackStack and an app-wide snackbar presenter are
 * provided through composition locals for pages and dialogs; the snackbar display
 * coroutine is collected here so it survives page navigation.
 *
 * Navigation 3:
 * - type-safe [NavKey] routes, flat back stack (start = [HomeTraining])
 * - [rememberViewModelStoreNavEntryDecorator] provides a per-entry ViewModelStoreOwner
 *   (Hilt factories work inside entries, VMs are cleared when the entry is popped)
 * - dialogs are entries decorated with [DialogSceneStrategy.dialog]
 * - system back on the single start entry is NOT intercepted by NavDisplay
 *   (isBackEnabled = previousEntries.isNotEmpty()), so it falls through to the
 *   Activity default and finishes it.
 */
@Composable
fun AppHost(
    navIntentBus: NavIntentBus,
    showAiCoach: Boolean = true,
    aiCoachContent: @Composable (
        onTabSelected: (HomeTab) -> Unit,
        onOpenSettings: () -> Unit,
        onAdoptSuggestion: (CoachSuggestion) -> Unit,
    ) -> Unit = { _, _, _ -> },
) {
    val navBackStack: NavBackStack<NavKey> = rememberNavBackStack(
        SavedStateConfiguration {
            serializersModule = NavKeySerializersModule
        },
        HomeTraining,
    )
    val appSnackbarHostState = remember {
        AppSnackbarHostState()
    }
    val back: () -> Unit = { navBackStack.removeLastOrNull() }
    val navigate: (NavKey) -> Unit = { navBackStack.add(it) }
    val selectTab: (HomeTab) -> Unit = { tab ->
        navBackStack.clear()
        navBackStack.add(tab.route)
    }
    val addWorkout = { navigate(AddWorkoutAction()) }
    val addBody = { navigate(AddBodyDetail) }
    val addTrainAction = { navigate(AddTrainAction(partId = 0, actionId = 0)) }
    LaunchedEffect(appSnackbarHostState) {
        appSnackbarHostState.messages.collect { display ->
            appSnackbarHostState.snackbarHostState.showSnackbar(
                message = getString(display.messageRes),
                withDismissAction = true,
            )
        }
    }
    LaunchedEffect(navIntentBus) {
        navIntentBus.observe().collect { action ->
            val target = sessionActionToNavKey(action, todayLocalDate()) ?: return@collect
            if (navBackStack.lastOrNull() != target) {
                navBackStack.add(target)
            }
        }
    }
    DailyFitnessTheme(darkTheme = false) {
        CompositionLocalProvider(
            LocalAppSnackbarHostState provides appSnackbarHostState,
            LocalShowAiCoach provides showAiCoach,
        ) {
            NavDisplay(
                backStack = navBackStack,
                onBack = back,
                modifier = Modifier.fillMaxSize(),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                sceneStrategies = listOf(SinglePaneSceneStrategy()),
                entryProvider = { key ->
                    when (key) {
                        is HomeTraining -> NavEntry(key) {
                            HomeWorkoutPage(
                                onOpenMonth = { navigate(WorkoutMonth(it)) },
                                onTabSelected = selectTab,
                                onAddWorkout = addWorkout,
                                onAddBody = addBody,
                                onAddTrainAction = addTrainAction,
                            )
                        }
                        is HomeBody -> NavEntry(key) {
                            BodyDetailPage(
                                onTabSelected = selectTab,
                                onAddWorkout = addWorkout,
                                onAddBody = addBody,
                                onAddTrainAction = addTrainAction,
                            )
                        }
                        is HomeTrainPart -> NavEntry(key) {
                            TrainStaticPage(
                                onTabSelected = selectTab,
                                onAddWorkout = addWorkout,
                                onAddBody = addBody,
                                onAddTrainAction = addTrainAction,
                                onPartClick = { navigate(TrainPartDetail(partId = it)) },
                            )
                        }
                        is HomeAiCoach -> NavEntry(key) {
                            aiCoachContent(
                                selectTab,
                                { navigate(AiCoachSettings) },
                                { navigate(AddWorkoutAction(suggestion = it)) },
                            )
                        }
                        is HomeSettings -> NavEntry(key) {
                            SettingsHomePage(
                                onTabSelected = selectTab,
                                onOpenAiSettings = { navigate(AiCoachSettings) },
                                onOpenExportData = { navigate(ExportData) },
                            )
                        }
                        is AiCoachSettings -> NavEntry(key) {
                            AiCoachSettingsPage(onBack = back)
                        }
                        is ExportData -> NavEntry(key) {
                            ExportDataPage(onBack = back)
                        }
                        is WorkoutMonth -> NavEntry(key) {
                            WorkoutMonthlyPage(
                                month = key.date,
                                onBack = back,
                                onAddWorkout = addWorkout,
                                onOpenDay = { navigate(TrainDay(date = it)) },
                            )
                        }
                        is TrainDay -> NavEntry(key) {
                            TrainingDayDetailPage(
                                date = key.date,
                                onBack = back,
                                onAddWorkout = addWorkout,
                            )
                        }
                        is AddWorkoutAction -> NavEntry(key) {
                            AddDailyWorkoutAction(
                                suggestion = key.suggestion,
                                onBack = back,
                            )
                        }
                        is AddBodyDetail -> NavEntry(key) {
                            AddDailyBodyDetail(onBack = back)
                        }
                        is TrainPartDetail -> NavEntry(key) {
                            TrainPartPage(
                                partId = key.partId,
                                onBack = back,
                                onOpenAddAction = { navigate(AddTrainAction(partId = it, actionId = 0)) },
                                onOpenAction = { navigate(TrainActionDetail(actionId = it)) },
                            )
                        }
                        is TrainActionDetail -> NavEntry(key) {
                            TrainActionPage(
                                actionId = key.actionId,
                                onBack = back,
                                onOpenEdit = { partId, actionId ->
                                    navigate(AddTrainAction(partId = partId, actionId = actionId))
                                },
                            )
                        }
                        is AddTrainAction -> NavEntry(key) {
                            AddTrainActionPage(
                                partId = key.partId,
                                actionId = key.actionId,
                                onBack = back,
                            )
                        }
                        else -> error("Unknown nav key: $key")
                    }
                },
            )
        }
    }
}

private fun todayLocalDate(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
