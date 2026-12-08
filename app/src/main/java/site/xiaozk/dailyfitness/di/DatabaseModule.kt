package site.xiaozk.dailyfitness.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.database.AppDataBase

/**
 * Qualifier of the debug-only [RoomDatabase.Builder] decorator (asset seed + query log).
 * Release builds never register it; [AppDataBase] falls back to the plain builder.
 */
const val DEBUG_DATABASE_BUILDER = "debugDatabaseBuilder"

/**
 * Android *construction* of the KMP `:database` module's database.
 *
 * The DAO accessors and the repository bindings live in `:database` itself
 * (`databaseRepositoriesModule`) because they are platform-free; only the builder needs
 * a `Context`. The iOS graph contributes the same shape with
 * `Room.databaseBuilder<AppDataBase>(name = ...)`.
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
}
