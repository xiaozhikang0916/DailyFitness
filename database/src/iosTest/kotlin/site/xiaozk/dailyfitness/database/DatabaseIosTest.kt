package site.xiaozk.dailyfitness.database

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import site.xiaozk.dailyfitness.database.model.DBDailyBodyData
import site.xiaozk.dailyfitness.database.model.DBUser
import kotlin.time.Instant

/**
 * Runtime smoke test for Room KMP on the iOS simulator.
 *
 * This is intentionally an `iosTest`: it verifies that the generated
 * [AppDatabaseConstructor], [androidx.sqlite.driver.bundled.BundledSQLiteDriver] and the
 * DAO SQL actually work on iOS, not merely that the module compiles.
 */
@OptIn(ExperimentalForeignApi::class)
class DatabaseIosTest {

    private lateinit var databasePath: String
    private lateinit var database: AppDataBase

    @BeforeTest
    fun setUp() {
        databasePath = NSTemporaryDirectory() + "dailyfitness-ios-test-${NSUUID().UUIDString}.db"
        database = createAppDatabase(databasePath)
    }

    @AfterTest
    fun tearDown() {
        database.close()
        removeIfPresent(databasePath)
        removeIfPresent("$databasePath-wal")
        removeIfPresent("$databasePath-shm")
    }

    @Test
    fun `opens the database and reads back inserted rows`() = runTest {
        database.userDao().createUser(DBUser(uid = 1, name = "iOS test user"))

        val users = database.userDao().getAllUsers()
        assertEquals(1, users.size)
        assertEquals("iOS test user", users.single().name)

        val recordedAt = Instant.fromEpochMilliseconds(1_700_000_000_000)
        database.bodyDao().addDailyPersonData(
            DBDailyBodyData(
                recordTime = recordedAt,
                userId = 1,
                weight = 70.5f,
                bustSize = 91.0f,
                waistSize = 76.0f,
                hipSize = 98.0f,
                bodyFat = 18.5f,
            )
        )

        val body = database.bodyDao().getAllPersonDailyDataFlow(userId = 1).first().single()
        assertEquals(70.5f, body.weight)
        assertEquals(91.0f, body.bustSize)
        assertEquals(recordedAt, body.recordTime)
        assertTrue(
            NSFileManager.defaultManager.fileExistsAtPath(databasePath),
            "the Room database file should exist at $databasePath",
        )
    }

    private fun removeIfPresent(path: String) {
        NSFileManager.defaultManager.removeItemAtPath(path, error = null)
    }
}
