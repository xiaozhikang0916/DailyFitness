package site.xiaozk.dailyfitness.page.action

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import site.xiaozk.dailyfitness.page.action.parts.AddTrainPartPage
import site.xiaozk.dailyfitness.repository.model.TrainActionStaticPage
import site.xiaozk.dailyfitness.repository.model.TrainPartStaticPage
import site.xiaozk.dailyfitness.widget.ScaffoldProperty
import site.xiaozk.dailyfitness.widget.SubPageScaffold
import site.xiaozk.dailyfitness.resources.*

/**
 * @author: xiaozhikang
 * @create: 2023/3/22
 */
@Composable
fun TrainPartPage(
    partId: Int,
    onBack: () -> Unit,
    onOpenAddAction: (Int) -> Unit,
    onOpenAction: (Int) -> Unit,
) {
    val viewModel = koinViewModel<TrainPartViewModel>(
        parameters = { parametersOf(partId, -1) },
    )
    val part = viewModel.trainPartStatic.collectAsState(initial = TrainPartStaticPage()).value
    var addTrainPartId by remember { mutableStateOf<Int?>(null) }
    if (part == null) {
        SideEffect {
            onBack()
        }
    } else {
        val title = stringResource(Res.string.title_train_part)
        val actionEditDesc = stringResource(Res.string.action_desc_edit_train_part)
        val actionAddDesc = stringResource(Res.string.action_desc_add_action)
        SubPageScaffold(
            title = title,
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        onOpenAddAction(part.trainPart.id)
                    }
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = actionAddDesc)
                }
                IconButton(
                    onClick = {
                        addTrainPartId = part.trainPart.id
                    }
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = actionEditDesc)
                }
            }
        ) { scaffoldProperty ->
            TrainPartPage(
                trainPartStaticPage = part,
                onTrainActionClick = { onOpenAction(it.action.id) },
                scaffoldProperty = scaffoldProperty,
            )
        }
        addTrainPartId?.let { id ->
            AddTrainPartPage(
                partId = id,
                onDismiss = { addTrainPartId = null },
            )
        }
    }
}

@Composable
fun TrainPartPage(
    trainPartStaticPage: TrainPartStaticPage,
    onTrainActionClick: (TrainActionStaticPage) -> Unit = {},
    scaffoldProperty: ScaffoldProperty = ScaffoldProperty(),
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .nestedScroll(scaffoldProperty.scrollConnection),
        contentPadding = scaffoldProperty.padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TrainPartCard(
                trainPartStaticPage = trainPartStaticPage,
                modifier = Modifier.fillMaxWidth(),
                isHead = true,
            )
        }
        items(trainPartStaticPage.actions) {
            TrainActionCard(
                actionPage = it,
                modifier = Modifier
                    .fillMaxWidth(),
            ) { onTrainActionClick(it) }
        }
    }
}
