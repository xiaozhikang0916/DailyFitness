package site.xiaozk.dailyfitness.page.action

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.model.HomeTrainPartPage
import site.xiaozk.dailyfitness.repository.model.TrainActionStaticPage
import site.xiaozk.dailyfitness.repository.model.TrainPartStaticPage

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/26
 */
class TrainPartViewModel(
    private val trainRepo: ITrainActionRepository,
    partId: Int,
    actionId: Int,
) : ViewModel() {

    val homeTrainPartStatic: Flow<HomeTrainPartPage> = trainRepo.getAllTrainPartStatics()

    val trainPartStatic: Flow<TrainPartStaticPage?> by lazy {
        trainRepo.getTrainPartStatic(partId = partId)
    }
    val trainActionStatic: Flow<TrainActionStaticPage?> by lazy {
        trainRepo.getTrainActionStatic(
            actionId = actionId
        )
    }
}