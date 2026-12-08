package site.xiaozk.dailyfitness.session

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.time.Instant

class SessionStoreIosTest {

    @Test
    fun `writes and reads session meta through DataStore`() = runTest {
        val directory = NSTemporaryDirectory() + "dailyfitness-session-${NSUUID().UUIDString}"
        val store = DataStoreSessionStore(createSessionDataStore(directory))

        assertFalse(store.observe().first().active)

        val startedAt = Instant.fromEpochMilliseconds(1_700_000_000_000)
        store.setActive(SessionMeta(active = true, startedAt = startedAt))

        val restored = store.observe().first()
        assertTrue(restored.active)
        assertEquals(startedAt, restored.startedAt)

        store.setActive(SessionMeta())
        assertFalse(store.observe().first().active)
    }
}
