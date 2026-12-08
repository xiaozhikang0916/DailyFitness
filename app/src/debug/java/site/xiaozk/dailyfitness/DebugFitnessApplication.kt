package site.xiaozk.dailyfitness

import org.koin.core.module.Module
import site.xiaozk.dailyfitness.di.debugDatabaseModule

/**
 * Debug variant entry point: extends [FitnessApplication] to add debug-only Koin modules.
 *
 * The debug `AndroidManifest.xml` points `android:name` at this class, so release builds
 * never load (or even reference) the debug database wiring. This mirrors what Hilt did
 * automatically with source-set-scoped `@Module`s.
 */
class DebugFitnessApplication : FitnessApplication() {

    override fun extraModules(): List<Module> = listOf(debugDatabaseModule)
}
