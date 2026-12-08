package site.xiaozk.dailyfitness.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Optional
import javax.inject.Qualifier
import javax.inject.Singleton
import site.xiaozk.dailyfitness.database.AppDataBase
import site.xiaozk.dailyfitness.database.dao.BodyDao
import site.xiaozk.dailyfitness.database.dao.TrainDao
import site.xiaozk.dailyfitness.database.dao.UserDao
import site.xiaozk.dailyfitness.database.dao.WorkoutDao
import site.xiaozk.dailyfitness.database.repo.DailyWorkoutRepository
import site.xiaozk.dailyfitness.database.repo.PersonDailyRepository
import site.xiaozk.dailyfitness.database.repo.TrainActionRepository
import site.xiaozk.dailyfitness.database.repo.UserRepository
import site.xiaozk.dailyfitness.repository.IDailyWorkoutRepository
import site.xiaozk.dailyfitness.repository.IPersonDailyRepository
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.IUserRepository

/**
 * Temporary Hilt bridge for the KMP `:database` module.
 *
 * The database module no longer carries Hilt annotations, so the Android app builds the
 * database and wires the DAOs/repositories here. This is replaced by Koin bindings when DI
 * is migrated.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseBindingsModule {

    @Provides
    @Singleton
    fun provideAppDataBaseBuilder(
        @ApplicationContext context: Context,
    ): RoomDatabase.Builder<AppDataBase> = Room.databaseBuilder(
        context = context,
        klass = AppDataBase::class.java,
        name = "fitness.db",
    )

    @Provides
    @Singleton
    fun provideAppDatabase(
        builder: RoomDatabase.Builder<AppDataBase>,
        @DebugDatabaseBuilder debugBuilder: Optional<RoomDatabase.Builder<AppDataBase>>,
    ): AppDataBase = debugBuilder.orElse(builder).build()

    @Provides
    fun provideWorkoutDao(database: AppDataBase): WorkoutDao = database.dailyDao()

    @Provides
    fun provideTrainDao(database: AppDataBase): TrainDao = database.trainDao()

    @Provides
    fun provideUserDao(database: AppDataBase): UserDao = database.userDao()

    @Provides
    fun provideBodyDao(database: AppDataBase): BodyDao = database.bodyDao()

    @Provides
    fun providePersonDailyRepository(bodyDao: BodyDao): IPersonDailyRepository =
        PersonDailyRepository(bodyDao)

    @Provides
    fun provideTrainActionRepository(trainDao: TrainDao): ITrainActionRepository =
        TrainActionRepository(trainDao)

    @Provides
    fun provideDailyWorkoutRepository(
        workoutDao: WorkoutDao,
        bodyDao: BodyDao,
    ): IDailyWorkoutRepository = DailyWorkoutRepository(workoutDao, bodyDao)

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): IUserRepository = UserRepository(userDao)
}

@Qualifier
annotation class DebugDatabaseBuilder

@Module
@InstallIn(SingletonComponent::class)
interface DebugDatabaseOptionalModule {
    @BindsOptionalOf
    @DebugDatabaseBuilder
    fun getDebugDatabaseBuilder(): RoomDatabase.Builder<AppDataBase>
}
