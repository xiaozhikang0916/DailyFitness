package site.xiaozk.dailyfitness.di

import android.content.Context
import site.xiaozk.dailyfitness.logging.Log
import androidx.core.content.ContextCompat
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.database.AppDataBase

/**
 * Debug-only database wiring: seeds from the bundled `fitness.db` asset and logs queries.
 *
 * This module is only referenced by `DebugFitnessApplication`, so it never reaches the
 * release compilation unit. `DatabaseModule` picks it up through
 * [DEBUG_DATABASE_BUILDER] and falls back to the plain builder in release.
 */
val debugDatabaseModule: Module = module {
    single<RoomDatabase.Builder<AppDataBase>>(named(DEBUG_DATABASE_BUILDER)) {
        val context: Context = get()
        get<RoomDatabase.Builder<AppDataBase>>()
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
}
