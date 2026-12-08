package site.xiaozk.dailyfitness.composeapp

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import site.xiaozk.dailyfitness.database.createAppDatabase
import site.xiaozk.dailyfitness.database.model.DBUser
import site.xiaozk.dailyfitness.logging.Log

@OptIn(ExperimentalForeignApi::class)
actual suspend fun loadDatabaseSummary(): String = withContext(Dispatchers.Default) {
    val documentsDirectory = NSSearchPathForDirectoriesInDomains(
        directory = NSDocumentDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
    val database = createAppDatabase("$documentsDirectory/fitness.db")

    try {
        if (database.userDao().getAllUsers().isEmpty()) {
            database.userDao().createUser(DBUser(name = "iOS user"))
        }
        val users = database.userDao().getAllUsers()
        "Room iOS OK: ${users.size} user(s), first=${users.firstOrNull()?.name ?: "-"}"
            .also { Log.i("DatabaseSummary", it) }
    } finally {
        database.close()
    }
}
