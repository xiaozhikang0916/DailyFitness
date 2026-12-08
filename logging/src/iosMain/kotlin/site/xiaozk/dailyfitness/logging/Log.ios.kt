package site.xiaozk.dailyfitness.logging

import platform.Foundation.NSLog

internal actual fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    val line = buildString {
        append(level.name)
        append('/')
        append(tag)
        append(": ")
        append(message)
        if (throwable != null) {
            append('\n')
            append(throwable.stackTraceToString())
        }
    }
    // NSLog treats its first argument as a format string; escape stray '%' characters.
    NSLog(line.replace("%", "%%"))
}
