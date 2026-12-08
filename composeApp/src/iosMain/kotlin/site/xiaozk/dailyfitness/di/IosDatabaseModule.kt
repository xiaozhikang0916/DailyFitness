package site.xiaozk.dailyfitness.di

import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import site.xiaozk.dailyfitness.database.AppDataBase
import site.xiaozk.dailyfitness.database.createAppDatabase

/**
 * iOS construction of the `:database` KMP database.
 *
 * Unlike Android there is no `Context` and no debug asset seed: the file lives in the
 * app's Documents directory (so it is visible through the Files app when document
 * sharing is enabled) and is built with `Room.databaseBuilder(name = path)` +
 * `BundledSQLiteDriver` inside `createAppDatabase`.
 *
 * The DAO / repository bindings come from `databaseRepositoriesModule`, shared with
 * Android.
 *
 * @param databasePath absolute file path. Tests pass a temporary path so every case starts
 *   from an empty database; the app keeps the default (`Documents/fitness.db`).
 */
fun iosDatabaseModule(databasePath: String = appDatabasePath()): Module = module {
    single<AppDataBase> { createAppDatabase(databasePath) }
}

/**
 * Absolute path of the iOS database file. `fitness.db` matches the Android file name so
 * backups and debug tooling look the same on both platforms.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun appDatabasePath(): String {
    val documents = NSSearchPathForDirectoriesInDomains(
        directory = NSDocumentDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
    return "$documents/fitness.db"
}
