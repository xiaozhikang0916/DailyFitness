package site.xiaozk.dailyfitness.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createSessionDataStore(
    directory: String = defaultSessionDirectory(),
): DataStore<Preferences> {
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )

    return PreferenceDataStoreFactory.createWithPath(
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        produceFile = { "$directory/workout_session.preferences_pb".toPath() },
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun defaultSessionDirectory(): String {
    val applicationSupport = NSSearchPathForDirectoriesInDomains(
        directory = NSApplicationSupportDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
    return "$applicationSupport/site.xiaozk.dailyfitness"
}

/**
 * Process-wide session store, mirroring Android's `preferencesDataStore` delegate.
 *
 * DataStore forbids two live instances for the same file, so the iOS module must hand out a
 * single instance no matter how often the Koin graph is created (tests restart it per case).
 */
private val defaultSessionStore: DataStore<Preferences> by lazy { createSessionDataStore() }

internal fun defaultSessionDataStore(): DataStore<Preferences> = defaultSessionStore
