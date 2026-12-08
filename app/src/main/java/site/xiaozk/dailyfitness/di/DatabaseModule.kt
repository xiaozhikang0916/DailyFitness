package site.xiaozk.dailyfitness.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.core.qualifier.named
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
 * Qualifier of the debug-only [RoomDatabase.Builder] decorator (asset seed + query log).
 * Release builds never register it; [AppDataBase] falls back to the plain builder.
 */
const val DEBUG_DATABASE_BUILDER = "debugDatabaseBuilder"

/**
 * Database graph of the KMP `:database` module.
 *
 * `:database` carries no DI annotations (its `commonMain` must compile for iOS), so the
 * Android host owns the wiring: build the database, expose the DAOs and bind the
 * repository implementations. This replaces the temporary Hilt `DatabaseBindingsModule`.
 *
 * The debug seed used to be an `@BindsOptionalOf`-style optional binding; Koin has no
 * optional bindings, so [AppDataBase] looks up the debug decorator by qualifier and
 * falls back when it is absent.
 */
val databaseModule: Module = module {
    single<RoomDatabase.Builder<AppDataBase>> {
        val context: Context = get()
        Room.databaseBuilder(context, AppDataBase::class.java, "fitness.db")
    }

    single {
        val base = get<RoomDatabase.Builder<AppDataBase>>()
        val debug = getOrNull<RoomDatabase.Builder<AppDataBase>>(named(DEBUG_DATABASE_BUILDER))
        (debug ?: base).build()
    }

    factory { get<AppDataBase>().dailyDao() }
    factory { get<AppDataBase>().trainDao() }
    factory { get<AppDataBase>().userDao() }
    factory { get<AppDataBase>().bodyDao() }

    factory<IPersonDailyRepository> { PersonDailyRepository(get()) }
    factory<ITrainActionRepository> { TrainActionRepository(get()) }
    factory<IDailyWorkoutRepository> { DailyWorkoutRepository(get(), get()) }
    single<IUserRepository> { UserRepository(get()) }
}
