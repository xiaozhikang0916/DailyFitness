@file:OptIn(kotlin.uuid.ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)

package site.xiaozk.dailyfitness.page.action.parts

import site.xiaozk.dailyfitness.logging.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import site.xiaozk.dailyfitness.base.ActionStatus
import site.xiaozk.dailyfitness.nav.AddFailedSnackbar
import site.xiaozk.dailyfitness.nav.AddSuccessSnackbar
import site.xiaozk.dailyfitness.nav.LocalAppSnackbarHostState
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.model.TrainPart
import site.xiaozk.dailyfitness.resources.*

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/27
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTrainPartPage(
    partId: Int,
    onDismiss: () -> Unit,
) {
    // 本地状态对话框：每次打开重新组合 → 新 key → 独立 VM 实例（避免复用上次输入/提交状态）
    val vmKey = remember { "add-train-part-$partId-${Uuid.random().toString()}" }
    val viewModel = koinViewModel<AddTrainPartViewModel>(
        key = vmKey,
        parameters = { parametersOf(partId) },
    )
    val state = viewModel.status.collectAsState()
    val appSnackbarHostState = LocalAppSnackbarHostState.current
    LaunchedEffect(key1 = state.value) {
        if (state.value.submitStatus == ActionStatus.Done) {
            appSnackbarHostState.showSnackbar(AddSuccessSnackbar)
            onDismiss()
        } else if (state.value.submitStatus is ActionStatus.Failed) {
            appSnackbarHostState.showSnackbar(AddFailedSnackbar)
        }
    }
    var name by remember(state.value.part) {
        mutableStateOf(state.value.part.partName)
    }
    val title = stringResource(
        if (state.value.part.id == 0) {
            Res.string.new_train_part
        } else {
            Res.string.edit_train_part
        }
    )
    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            TextButton(onClick = { viewModel.addPart(name) }) {
                Text(text = stringResource(Res.string.dialog_action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(text = stringResource(Res.string.dialog_action_cancel))
            }
        },
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .padding(all = 4.dp)
                    .fillMaxWidth()
            )
        },
    )
}

class AddTrainPartViewModel(
    private val repo: ITrainActionRepository,
    partId: Int,
) : ViewModel() {

    private val _status = MutableStateFlow(AddTrainPartState())
    val status = _status.asStateFlow()

    init {
        Log.i("AddTrainPart", "Load part with part id $partId")
        viewModelScope.launch {
            _status.emitAll(
                repo.getActionsOfPart(partId).map {
                    AddTrainPartState(
                        it.part,
                    )
                }
            )
        }
    }

    fun addPart(name: String) {
        viewModelScope.launch {
            val current = status.value
            _status.emit(current.copy(submitStatus = ActionStatus.Loading))
            try {
                repo.addOrUpdateTrainPart(current.part.copy(partName = name))
                _status.emit(current.copy(submitStatus = ActionStatus.Done))
            } catch (e: Exception) {
                Log.e("AddTrainPart", "Add part failed", e)
                _status.emit(current.copy(submitStatus = ActionStatus.Failed(e)))
            }
        }
    }
}

data class AddTrainPartState(
    val part: TrainPart = TrainPart(),
    val submitStatus: ActionStatus = ActionStatus.Idle,
)
