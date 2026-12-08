package site.xiaozk.dailyfitness.di

import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.room.RoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import site.xiaozk.dailyfitness.database.AppDataBase

/**
 * Debug-only database wiring: seeds from the bundled [fitness.db] asset and logs queries.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseDebugModule {

    @Provides
    @Singleton
    @DebugDatabaseBuilder
    fun provideDebugDatabaseBuilder(
        @ApplicationContext context: Context,
        builder: RoomDatabase.Builder<AppDataBase>,
    ): RoomDatabase.Builder<AppDataBase> = builder
        .createFromAsset("fitness.db")
        .setQueryCallback(
            queryCallback = object : RoomDatabase.QueryCallback {
                override fun onQuery(sqlQuery: String, bindArgs: List<Any?>) {
                    Log.d(
                        "Database",
                        "Querying $sqlQuery, args ${bindArgs.joinToString { it.toString() }}",
                    )
                }
            },
            executor = ContextCompat.getMainExecutor(context),
        )
}
