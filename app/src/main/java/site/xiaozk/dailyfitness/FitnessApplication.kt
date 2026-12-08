package site.xiaozk.dailyfitness

import android.app.Application
import android.content.pm.ApplicationInfo
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import org.koin.core.module.Module
import site.xiaozk.dailyfitness.di.KoinLogcatLogger
import site.xiaozk.dailyfitness.di.appModules

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/2/25
 *
 * Sole DI container of the app: the Koin graph is started here, once, before any
 * Activity/Service is created (services rely on `KoinComponent.inject()`).
 *
 * The class is `open` so the debug variant can add its own modules through
 * [extraModules] (see `DebugFitnessApplication`).
 */
open class FitnessApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            logger(KoinLogcatLogger(if (isDebuggable) Level.DEBUG else Level.INFO))
            modules(appModules(this@FitnessApplication) + extraModules())
        }
    }

    /**
     * Variant-specific additions (empty for release).
     *
     * Kept as a method instead of a `BuildConfig.DEBUG` branch so the release
     * compilation unit never references debug-only code.
     */
    protected open fun extraModules(): List<Module> = emptyList()

    private val isDebuggable: Boolean
        get() = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}
