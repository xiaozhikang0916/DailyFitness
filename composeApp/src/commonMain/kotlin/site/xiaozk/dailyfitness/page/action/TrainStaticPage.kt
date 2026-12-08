package site.xiaozk.dailyfitness.page.action

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import site.xiaozk.dailyfitness.nav.TrainPartDetail
import site.xiaozk.dailyfitness.repository.model.HomeTrainPartPage
import site.xiaozk.dailyfitness.repository.model.TrainPartStaticPage
import site.xiaozk.dailyfitness.widget.HomePageScaffold
import site.xiaozk.dailyfitness.widget.ScaffoldProperty
import site.xiaozk.dailyfitness.resources.*
import site.xiaozk.dailyfitness.nav.HomeTab

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/26
 */

@Composable
fun TrainStaticPage(
    onTabSelected: (HomeTab) -> Unit,
    onAddWorkout: () -> Unit,
    onAddBody: () -> Unit,
    onAddTrainAction: () -> Unit,
    onPartClick: (Int) -> Unit,
) {
    val viewModel = koinViewModel<TrainPartViewModel>(
        parameters = { parametersOf(-1, -1) },
    )
    val part = viewModel.homeTrainPartStatic.collectAsState(initial = HomeTrainPartPage()).value
    val title = stringResource(Res.string.title_train_part)
    HomePageScaffold(
        title = title,
        currentTab = HomeTab.TRAIN_PART,
        onTabSelected = onTabSelected,
        onAddWorkout = onAddWorkout,
        onAddBody = onAddBody,
        onAddTrainAction = onAddTrainAction,
    ) { scaffoldProperty ->
        TrainStaticPage(
            homeTrainPartPage = part,
            onPartClick = { onPartClick(it.trainPart.id) },
            scaffoldProperty = scaffoldProperty,
        )
    }
}

@Composable
fun TrainStaticPage(
    homeTrainPartPage: HomeTrainPartPage,
    onPartClick: (TrainPartStaticPage) -> Unit = {},
    scaffoldProperty: ScaffoldProperty = ScaffoldProperty(),
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scaffoldProperty.scrollConnection)
            .padding(all = 12.dp),
        contentPadding = scaffoldProperty.padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeTrainPartHeadCard(homeTrainPartPage)
        }
        items(homeTrainPartPage.parts) {
            TrainPartCard(
                trainPartStaticPage = it,
                modifier = Modifier
                    .fillMaxWidth()
            ) { onPartClick(it) }
        }
    }
}
