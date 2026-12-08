package site.xiaozk.dailyfitness.di

import site.xiaozk.dailyfitness.logging.Log
import org.koin.core.logger.KOIN_TAG
import org.koin.core.logger.Level
import org.koin.core.logger.Logger

/**
 * Koin logger that keeps Koin's usual `KOIN` logcat tag.
 *
 * The project deliberately does not depend on `koin-android`: it would put
 * appcompat / fragment-ktx / activity-ktx on the app's compile classpath and it is an
 * Android-only artifact, while this DI graph must stay reusable for iOS. Koin's
 * platform-agnostic `PrintLogger` writes to stdout (logcat tag `System.out`), so this
 * tiny logger is the price of keeping Koin's diagnostics under the expected tag.
 */
class KoinLogcatLogger(level: Level = Level.INFO) : Logger(level) {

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
