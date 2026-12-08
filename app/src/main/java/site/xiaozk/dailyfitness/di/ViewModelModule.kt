package site.xiaozk.dailyfitness.di

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import site.xiaozk.dailyfitness.page.action.DeleteTrainActionViewModel
import site.xiaozk.dailyfitness.page.action.TrainPartViewModel
import site.xiaozk.dailyfitness.page.action.parts.AddTrainActionReducer
import site.xiaozk.dailyfitness.page.action.parts.AddTrainActionViewModel
import site.xiaozk.dailyfitness.page.action.parts.AddTrainPartViewModel
import site.xiaozk.dailyfitness.page.body.BodyViewModel
import site.xiaozk.dailyfitness.page.body.add.AddDailyBodyReducer
import site.xiaozk.dailyfitness.page.body.add.AddDailyBodyViewModel
import site.xiaozk.dailyfitness.page.training.HomeWorkoutPageViewModel
import site.xiaozk.dailyfitness.page.training.TrainingDayDetailViewModel
import site.xiaozk.dailyfitness.page.training.WorkoutMonthlyPageViewModel
import site.xiaozk.dailyfitness.page.training.add.AddDailyWorkoutViewModel
import site.xiaozk.dailyfitness.page.training.add.AddWorkoutStateMachine
import site.xiaozk.dailyfitness.page.training.add.DeleteDailyWorkoutViewModel

/**
 * ViewModels and reducers owned by `:app`.
 *
 * `@HiltViewModel` + `@AssistedInject` / `@AssistedFactory` map onto Koin as follows:
 * - no assisted parameter -> `viewModel { X(get(), ...) }`;
 * - assisted parameter(s) -> `viewModel { params -> X(get(), params.get(0)) }`. The
 *   parameters exist only while the instance is created, which matches
 *   `@AssistedInject` exactly. They are read by **index**, never by type:
 *   `partId` / `actionId` are both `Int`.
 *
 * The caller side is `koinViewModel(parameters = { parametersOf(...) })` from
 * `org.koin.compose.viewmodel`.
 *
 * Note: that artifact depends on `koin-android` (via `koin-compose`), which puts
 * appcompat / fragment-ktx / activity-ktx on the app compile classpath. This is a
 * conscious trade-off - see the DI section of `AGENT.md` / the migration plan.
 *
 * `AddWorkoutStateMachine` is a parameterized factory: it takes the optional AI
 * suggestion. The ViewModel therefore asks for it with explicit parameters
 * (`get { parametersOf(...) }`) instead of relying on parameter propagation.
 */
val appViewModelModule: Module = module {
    viewModel { HomeWorkoutPageViewModel(get(), get(), get()) }

    viewModel { params -> WorkoutMonthlyPageViewModel(get(), get(), params.get(0)) }
    viewModel { params -> TrainingDayDetailViewModel(get(), get(), params.get(0)) }
    viewModel { params -> DeleteDailyWorkoutViewModel(get(), get(), params.get(0)) }

    viewModel { params -> BodyViewModel(get(), get(), params.get(0)) }

    factory { AddDailyBodyReducer(get(), get()) }
    viewModel { AddDailyBodyViewModel(get()) }

    viewModel { params -> TrainPartViewModel(get(), params.get(0), params.get(1)) }
    viewModel { params -> DeleteTrainActionViewModel(get(), params.get(0)) }

    factory { AddTrainActionReducer(get()) }
    viewModel { params -> AddTrainActionViewModel(get(), params.get(0), params.get(1)) }

    viewModel { params -> AddTrainPartViewModel(get(), params.get(0)) }

    factory { params ->
        AddWorkoutStateMachine(get(), get(), get(), params.get(0))
    }
    viewModel { params ->
        AddDailyWorkoutViewModel(get { parametersOf(params.get(0)) })
    }
}
