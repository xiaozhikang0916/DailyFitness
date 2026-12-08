package site.xiaozk.dailyfitness.nav

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Bridges platform navigation actions (Android notification intents, future iOS deep
 * links) into the common AppHost. Only the action string is platform-neutral; the
 * platform shell maps its own intent/URL representation before emitting.
 *
 * SharedFlow (not StateFlow) on purpose: navigation is an event, not state - no sticky
 * replay so a restored activity never re-navigates. Buffer keeps at most one pending
 * event (DROP_OLDEST), so rapid taps lose nothing critical.
 */
class NavIntentBus {

    private val _actions = MutableSharedFlow<String?>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    fun emit(action: String?) {
        _actions.tryEmit(action)
    }

    fun observe(): Flow<String?> = _actions.asSharedFlow()
}
