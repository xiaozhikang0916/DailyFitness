package site.xiaozk.dailyfitness.aicoach.config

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

/**
 * iOS AI Coach config store, kept next to the Android one in spirit: a single
 * preferences file under the app's Application Support directory.
 *
 * The file name matches the Android DataStore (`ai_coach_config.preferences_pb`), so the
 * two hosts behave identically when the settings screen is shared.
 */
@OptIn(ExperimentalForeignApi::class)
fun createAiCoachConfigDataStore(
    directory: String = defaultAiCoachDirectory(),
): DataStore<Preferences> {
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )

    return PreferenceDataStoreFactory.createWithPath(
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        produceFile = { "$directory/ai_coach_config.preferences_pb".toPath() },
    )
}

/**
 * Process-wide instance, mirroring Android's `preferencesDataStore` delegate: DataStore
 * rejects two live stores for the same file, so the Koin graph must not create a new one on
 * every start.
 */
private val defaultConfigStore: DataStore<Preferences> by lazy { createAiCoachConfigDataStore() }

fun defaultAiCoachConfigDataStore(): DataStore<Preferences> = defaultConfigStore

@OptIn(ExperimentalForeignApi::class)
private fun defaultAiCoachDirectory(): String {
    val applicationSupport = NSSearchPathForDirectoriesInDomains(
        directory = NSApplicationSupportDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
    return "$applicationSupport/site.xiaozk.dailyfitness"
}
