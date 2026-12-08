package site.xiaozk.dailyfitness.logging

import android.util.Log as AndroidLog

internal actual fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    when (level) {
        LogLevel.DEBUG -> AndroidLog.d(tag, message)
        LogLevel.INFO -> AndroidLog.i(tag, message)
        LogLevel.WARN -> if (throwable == null) {
            AndroidLog.w(tag, message)
        } else {
            AndroidLog.w(tag, message, throwable)
        }
        LogLevel.ERROR -> if (throwable == null) {
            AndroidLog.e(tag, message)
        } else {
            AndroidLog.e(tag, message, throwable)
        }
    }
}
