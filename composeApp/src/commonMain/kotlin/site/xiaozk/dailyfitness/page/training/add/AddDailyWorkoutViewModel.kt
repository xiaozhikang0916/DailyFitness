package site.xiaozk.dailyfitness.page.training.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freeletics.flowredux2.FlowReduxStateMachine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/26
 */
class AddDailyWorkoutViewModel(
    stateMachineFactory: AddWorkoutStateMachine,
) : ViewModel() {

    private val machine: FlowReduxStateMachine<StateFlow<AddWorkoutUiState>, AddWorkoutAction> =
        stateMachineFactory.launchIn(viewModelScope)

    val state: StateFlow<AddWorkoutUiState>
        get() = machine.state

    init {
        // Keep the machine running even before Compose subscribes.
        viewModelScope.launch { machine.state.collect { } }
    }

    fun dispatch(action: AddWorkoutAction) {
        machine.dispatchAction(action)
    }
}
