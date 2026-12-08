package site.xiaozk.dailyfitness.session.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.session.createSessionDataStore
import site.xiaozk.dailyfitness.session.defaultSessionDataStore

/**
 * iOS session wiring: DataStore lives under Application Support.
 *
 * The instance is process-wide (see [defaultSessionDataStore]) because DataStore rejects two
 * live stores for the same file.
 */
fun sessionIosModule(directory: String? = null): Module = module {
    single<DataStore<Preferences>>(named(SESSION_DATA_STORE)) {
        if (directory == null) defaultSessionDataStore() else createSessionDataStore(directory)
    }
}
