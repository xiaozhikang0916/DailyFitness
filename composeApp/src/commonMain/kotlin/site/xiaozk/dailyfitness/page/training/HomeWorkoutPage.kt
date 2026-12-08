package site.xiaozk.dailyfitness.page.training

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import site.xiaozk.calendar.Calendar
import site.xiaozk.dailyfitness.base.ActionStatus
import site.xiaozk.dailyfitness.widget.HomePageScaffold
import site.xiaozk.dailyfitness.widget.ScaffoldProperty
import site.xiaozk.dailyfitness.resources.*
import site.xiaozk.dailyfitness.utils.formatDateMedium
import site.xiaozk.dailyfitness.nav.HomeTab
import kotlinx.datetime.YearMonth

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/24
 */

/**
 * Display the list of daily training page,
 */
@Composable
fun HomeWorkoutPage(
    onOpenMonth: (YearMonth) -> Unit,
    onTabSelected: (HomeTab) -> Unit,
    onAddWorkout: () -> Unit,
    onAddBody: () -> Unit,
    onAddTrainAction: () -> Unit,
) {
    val homeViewModel: HomeWorkoutPageViewModel = koinViewModel()
    val title = stringResource(Res.string.title_home_workout)
    val workoutDayList = homeViewModel.pageData.collectAsState()
    val sessionActive by homeViewModel.sessionState.collectAsState()
    val sessionLauncher = rememberWorkoutSessionLauncher()
    val onStartWorkout: () -> Unit = { sessionLauncher.startWorkout() }
    HomePageScaffold(
        title = title,
        currentTab = HomeTab.TRAINING,
        onTabSelected = onTabSelected,
        sessionActive = sessionActive.active,
        onStartWorkout = onStartWorkout,
        onFinishWorkout = { homeViewModel.finishSession() },
        onAddWorkout = onAddWorkout,
        onAddBody = onAddBody,
        onAddTrainAction = onAddTrainAction,
    ) { scaffoldProperty ->
        HomeWorkoutPage(
            state = workoutDayList.value,
            onOpenMonth = onOpenMonth,
            scaffoldProperty = scaffoldProperty,
        )
    }
}

@Composable
fun HomeWorkoutPage(
    state: HomeWorkoutPageState,
    onOpenMonth: (YearMonth) -> Unit,
    scaffoldProperty: ScaffoldProperty = ScaffoldProperty(),
) {
    val data = state.homePageState
    val monthData = data.monthStatic
    val routeToMonthSummary = Modifier.clickable {
        onOpenMonth(monthData.month)
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .nestedScroll(scaffoldProperty.scrollConnection),
        contentPadding = PaddingValues(
            top = scaffoldProperty.padding.calculateTopPadding(),
            bottom = scaffoldProperty.padding.calculateBottomPadding() + 12.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "calendar", span = { GridItemSpan(2) }) {
            Calendar(
                displayMonth = monthData.displayMonth,
                modifier = routeToMonthSummary,
                showOverlappingDays = false,
                showMonthNavigator = false,
            ) {
                DayWithWorkout(day = it, workout = monthData[it.date])
            }
        }
        if (state.loadStatus != ActionStatus.Idle) {
            item(key = "month") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_count_monthly),
                    content = monthData.monthTrainedDay.toString(),
                    subContent = stringResource(Res.string.label_home_workout_count_unit),
                    modifier = routeToMonthSummary
                )
            }
            item(key = "week") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_count_weekly),
                    content = monthData.getWeekTrainedDay().toString(),
                    subContent = stringResource(Res.string.label_home_workout_count_unit),
                )
            }
        }
        data.weight?.let {
            item(key = "weight") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_latest_weight),
                    content = it.data.second.toString(),
                    subContent = stringResource(Res.string.label_weight_unit_kg),
                    bottom = formatDateMedium(it.data.first)
                )
            }
        }
        data.bustSize?.let {
            item(key = "bust") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_latest_bust_size),
                    content = it.data.second.toString(),
                    subContent = stringResource(Res.string.label_length_unit_cm),
                    bottom = formatDateMedium(it.data.first)
                )
            }
        }
        data.waistSize?.let {
            item(key = "waist") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_latest_waist_size),
                    content = it.data.second.toString(),
                    subContent = stringResource(Res.string.label_length_unit_cm),
                    bottom = formatDateMedium(it.data.first)
                )
            }
        }
        data.hipSize?.let {
            item(key = "hip") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_latest_hip_size),
                    content = it.data.second.toString(),
                    subContent = stringResource(Res.string.label_length_unit_cm),
                    bottom = formatDateMedium(it.data.first)
                )
            }
        }
        data.bodyFat?.let {
            item(key = "fat") {
                HomeWorkoutStaticsCard(
                    title = stringResource(Res.string.label_home_workout_latest_body_fat),
                    content = it.data.second.toString(),
                    subContent = stringResource(Res.string.label_count_unit_percentage),
                    bottom = formatDateMedium(it.data.first)
                )
            }
        }
    }
}
