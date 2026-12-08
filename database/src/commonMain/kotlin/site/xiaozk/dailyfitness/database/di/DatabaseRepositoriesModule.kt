package site.xiaozk.dailyfitness.database.di

import org.koin.core.module.Module
import org.koin.dsl.module
import site.xiaozk.dailyfitness.database.AppDataBase
import site.xiaozk.dailyfitness.database.repo.DailyWorkoutRepository
import site.xiaozk.dailyfitness.database.repo.PersonDailyRepository
import site.xiaozk.dailyfitness.database.repo.TrainActionRepository
import site.xiaozk.dailyfitness.database.repo.UserRepository
import site.xiaozk.dailyfitness.repository.IDailyWorkoutRepository
import site.xiaozk.dailyfitness.repository.IPersonDailyRepository
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.IUserRepository

/**
 * Repository half of the `:database` graph: DAO accessors plus the bindings of the
 * `:repository` interfaces to their Room implementations.
 *
 * Platform-free on purpose: the hosts only differ in how they *build* [AppDataBase]
 * (Android `Room.databaseBuilder(context, ...)`, iOS `Room.databaseBuilder(name = path)`),
 * so those two modules stay small and this one is shared by both targets.
 *
 * DAOs are `factory` (they are cheap, stateless Room proxies) while
 * [IUserRepository] is a `single` because callers share its in-memory user state.
 */
val databaseRepositoriesModule: Module = module {
    factory { get<AppDataBase>().dailyDao() }
    factory { get<AppDataBase>().trainDao() }
    factory { get<AppDataBase>().userDao() }
    factory { get<AppDataBase>().bodyDao() }

    factory<IPersonDailyRepository> { PersonDailyRepository(get()) }
    factory<ITrainActionRepository> { TrainActionRepository(get()) }
    factory<IDailyWorkoutRepository> { DailyWorkoutRepository(get(), get()) }
    single<IUserRepository> { UserRepository(get()) }
}
