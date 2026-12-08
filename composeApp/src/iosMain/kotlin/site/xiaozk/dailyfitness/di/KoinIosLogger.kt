package site.xiaozk.dailyfitness.di

import org.koin.core.logger.KOIN_TAG
import org.koin.core.logger.Level
import org.koin.core.logger.Logger
import site.xiaozk.dailyfitness.logging.Log

/**
 * iOS counterpart of [KoinLogcatLogger]: keeps Koin diagnostics under the `KOIN` tag in
 * the Xcode console instead of writing them to stdout.
 */
class KoinIosLogger(level: Level = Level.INFO) : Logger(level) {

    override fun display(level: Level, msg: String) {
        when (level) {
            Level.DEBUG -> Log.d(KOIN_TAG, msg)
            Level.INFO -> Log.i(KOIN_TAG, msg)
            Level.WARNING -> Log.w(KOIN_TAG, msg)
            Level.ERROR -> Log.e(KOIN_TAG, msg)
            Level.NONE -> Unit
        }
    }
}
