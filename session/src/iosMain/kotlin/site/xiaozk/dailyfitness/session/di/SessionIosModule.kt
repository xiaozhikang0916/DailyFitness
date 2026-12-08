package site.xiaozk.dailyfitness.session.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.session.createSessionDataStore

/** iOS session wiring: DataStore lives under Application Support. */
val sessionIosModule: Module = module {
    single<DataStore<Preferences>>(named(SESSION_DATA_STORE)) {
        createSessionDataStore()
    }
}
