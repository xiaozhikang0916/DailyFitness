package site.xiaozk.dailyfitness.di

import ai.koog.http.client.KoogHttpClient
import ai.koog.http.client.ktor.KtorKoogHttpClient
import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import site.xiaozk.dailyfitness.aicoach.engine.CoachLocaleProvider
import site.xiaozk.dailyfitness.export.AndroidExportDirectoryProvider
import site.xiaozk.dailyfitness.nav.AppSessionNavProvider
import site.xiaozk.dailyfitness.nav.NavIntentBus
import site.xiaozk.dailyfitness.settings.ui.ExportDirectoryProvider
import site.xiaozk.dailyfitness.session.WorkoutSessionNavProvider

/**
 * Qualifier of the AI Coach config [DataStore].
 *
 * Hilt only had a single `DataStore<Preferences>` binding, so no qualifier was needed.
 * Koin needs one now: the session module owns a second preferences store (DataStore per
 * feature), and a bare `DataStore<Preferences>` binding would make the two ambiguous.
 */
const val AI_COACH_DATA_STORE = "aiCoachConfig"

private val Context.aiCoachConfigDataStore by preferencesDataStore(name = "ai_coach_config")

/**
 * Platform capabilities the DI graph needs from the Android host.
 *
 * Everything that touches a `Context` lives here: the domain modules receive these
 * instances and stay platform-free, exactly like they did under Hilt
 * (`DomainBindingsModule` + the `di/` host modules).
 *
 * The [Application] is passed in explicitly instead of using `koin-android`'s
 * `androidContext()` - see [KoinLogcatLogger] for the reasoning.
 */
fun platformModule(application: Application): Module = platformModuleOf { application }

/**
 * Test seam of [platformModule]: the graph *structure* (types + qualifiers) must not
 * depend on a concrete `Application`, so `KoinGraphTest` can load it on the JVM without
 * instantiating any Android class.
 */
internal fun platformModuleOf(contextProvider: () -> Context): Module = module {
    single<Context> { contextProvider() }

    single<DataStore<Preferences>>(named(AI_COACH_DATA_STORE)) {
        contextProvider().aiCoachConfigDataStore
    }

    // Host-side HTTP transport for :ai-coach. An explicit factory is required anyway:
    // koog's ServiceLoader default does not resolve in Android local unit tests (AAR
    // META-INF/services are not merged) and would be ambiguous with several engines.
    single<KoogHttpClient.Factory> {
        KtorKoogHttpClient.Factory(
            baseClient = HttpClient(OkHttp),
            withSse = false,
        )
    }

    // Language the AI Coach answers in, read once when the singleton is created; a
    // language change therefore only takes effect after a process restart (intentional:
    // the engine does not rebuild on configuration changes).
    single {
        CoachLocaleProvider {
            contextProvider().resources.configuration.locales[0].toLanguageTag()
        }
    }

    single { NavIntentBus() }

    single { AndroidExportDirectoryProvider(get()) }
    single<ExportDirectoryProvider> { get<AndroidExportDirectoryProvider>() }

    single { AppSessionNavProvider(get()) }
    single<WorkoutSessionNavProvider> { get<AppSessionNavProvider>() }
}
