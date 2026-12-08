package site.xiaozk.dailyfitness.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/**
 * Creates the iOS database at [path].
 *
 * The iOS app owns the container path (for example under `NSDocumentDirectory`); this
 * module only configures Room and the bundled SQLite driver.
 */
fun createAppDatabase(path: String): AppDataBase =
    Room.databaseBuilder<AppDataBase>(name = path)
        .setDriver(BundledSQLiteDriver())
        .build()
