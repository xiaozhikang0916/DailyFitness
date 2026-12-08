package site.xiaozk.dailyfitness.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

/**
 * Minimal persisted session state. Everything else (set counts, current action)
 * is derived from the repository, so only the two fields below survive
 * process death.
 */
data class SessionMeta(
    val active: Boolean = false,
    val startedAt: Instant? = null,
)

interface SessionStore {
    fun observe(): Flow<SessionMeta>
    suspend fun setActive(meta: SessionMeta)
}

/**
 * Common DataStore-backed implementation. Platform source sets provide the
 * [DataStore] instance (Android uses its Context delegate, iOS builds a path in
 * the application container).
 */
class DataStoreSessionStore(
    private val dataStore: DataStore<Preferences>,
) : SessionStore {

    private object Keys {
        val ACTIVE = booleanPreferencesKey("active")
        val STARTED_AT = longPreferencesKey("started_at")
    }

    override fun observe(): Flow<SessionMeta> = dataStore.data.map { prefs ->
        SessionMeta(
            active = prefs[Keys.ACTIVE] ?: false,
            startedAt = prefs[Keys.STARTED_AT]?.let(Instant::fromEpochMilliseconds),
        )
    }

    override suspend fun setActive(meta: SessionMeta) {
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE] = meta.active
            if (meta.startedAt != null) {
                prefs[Keys.STARTED_AT] = meta.startedAt.toEpochMilliseconds()
            } else {
                prefs.remove(Keys.STARTED_AT)
            }
        }
    }
}
