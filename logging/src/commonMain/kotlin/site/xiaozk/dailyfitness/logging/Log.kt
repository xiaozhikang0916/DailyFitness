package site.xiaozk.dailyfitness.logging

/**
 * Minimal cross-platform logging facade.
 *
 * Android uses `android.util.Log`; iOS uses the native `NSLog`. Keeping this in a
 * dedicated module lets common and iOS code log without leaking `android.util.Log`
 * outside Android source sets.
 */
object Log {

    fun d(tag: String, message: String) {
        platformLog(LogLevel.DEBUG, tag, message, null)
    }

    fun i(tag: String, message: String) {
        platformLog(LogLevel.INFO, tag, message, null)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        platformLog(LogLevel.WARN, tag, message, throwable)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        platformLog(LogLevel.ERROR, tag, message, throwable)
    }
}

internal enum class LogLevel { DEBUG, INFO, WARN, ERROR }

internal expect fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
)
