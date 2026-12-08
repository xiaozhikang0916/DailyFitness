package site.xiaozk.dailyfitness.di

import ai.koog.http.client.KoogHttpClient
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import site.xiaozk.dailyfitness.aicoach.a2ui.A2uiCapabilityProvider
import site.xiaozk.dailyfitness.aicoach.config.AiCoachConfigProvider
import site.xiaozk.dailyfitness.aicoach.config.DataStoreAiCoachConfigStore
import site.xiaozk.dailyfitness.aicoach.engine.AiCoachEngine
import site.xiaozk.dailyfitness.aicoach.engine.CoachLocaleProvider
import site.xiaozk.dailyfitness.aicoach.engine.IAiCoach
import site.xiaozk.dailyfitness.aicoach.llm.KoogPlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.LlmSessionFactory
import site.xiaozk.dailyfitness.aicoach.llm.PlanExecutor
import site.xiaozk.dailyfitness.aicoach.llm.RealLlmSessionFactory
import site.xiaozk.dailyfitness.repository.IAiCoachConfigStore
import site.xiaozk.dailyfitness.repository.IDailyWorkoutRepository
import site.xiaozk.dailyfitness.repository.IPersonDailyRepository
import site.xiaozk.dailyfitness.repository.ISettingRepository
import site.xiaozk.dailyfitness.repository.ITrainActionRepository
import site.xiaozk.dailyfitness.repository.IUserRepository
import site.xiaozk.dailyfitness.settings.FitnessSettings

/**
 * Temporary Hilt bridge for the KMP domain modules.
 *
 * [:repository], [:settings] and [:ai-coach] no longer carry `javax.inject`
 * annotations because those modules are compiled for iOS as well. The Android app
 * keeps Hilt for now and wires the domain objects here; this module is replaced by
 * Koin bindings when DI is migrated.
 */
@Module
@InstallIn(SingletonComponent::class)
object DomainBindingsModule {

    @Provides
    @Singleton
    fun provideSettingRepository(
        userRepository: IUserRepository,
        dailyWorkoutRepository: IDailyWorkoutRepository,
        personDailyRepository: IPersonDailyRepository,
        trainActionRepository: ITrainActionRepository,
    ): ISettingRepository = FitnessSettings(
        userRepo = userRepository,
        dailyWorkoutRepo = dailyWorkoutRepository,
        personDataRepo = personDailyRepository,
        trainRepo = trainActionRepository,
    )

    @Provides
    @Singleton
    fun provideAiCoachConfigStore(
        dataStore: DataStore<Preferences>,
    ): IAiCoachConfigStore = DataStoreAiCoachConfigStore(dataStore)

    @Provides
    @Singleton
    fun provideAiCoachConfigProvider(
        configStore: IAiCoachConfigStore,
    ): AiCoachConfigProvider = AiCoachConfigProvider(configStore)

    @Provides
    @Singleton
    fun provideLlmSessionFactory(
        httpClientFactory: KoogHttpClient.Factory,
    ): LlmSessionFactory = RealLlmSessionFactory(httpClientFactory)

    @Provides
    @Singleton
    fun providePlanExecutor(
        configProvider: AiCoachConfigProvider,
        sessionFactory: LlmSessionFactory,
    ): PlanExecutor = KoogPlanExecutor(
        configProvider = configProvider,
        sessionFactory = sessionFactory,
    )

    @Provides
    @Singleton
    fun provideAiCoach(
        configProvider: AiCoachConfigProvider,
        userRepository: IUserRepository,
        dailyWorkoutRepository: IDailyWorkoutRepository,
        trainActionRepository: ITrainActionRepository,
        planExecutor: PlanExecutor,
        coachLocaleProvider: CoachLocaleProvider,
        a2uiCapabilityProvider: A2uiCapabilityProvider,
    ): IAiCoach = AiCoachEngine(
        configProvider = configProvider,
        userRepository = userRepository,
        workoutRepository = dailyWorkoutRepository,
        trainRepository = trainActionRepository,
        planExecutor = planExecutor,
        coachLocaleProvider = coachLocaleProvider,
        a2uiCapabilityProvider = a2uiCapabilityProvider,
    )
}
