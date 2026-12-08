package site.xiaozk.dailyfitness.aicoach.ui.a2ui

import androidx.a2ui.compose.ui.toJsonSchemaString
import site.xiaozk.dailyfitness.aicoach.a2ui.A2uiCapabilityProvider

/**
 * App-side [A2uiCapabilityProvider]: exposes [DailyFitnessA2uiCatalog] to the
 * domain layer (prompt building) without pulling Compose into `:ai-coach`.
 */
class DailyFitnessA2uiCapabilityProvider() : A2uiCapabilityProvider {

    override val catalogId: String = DailyFitnessA2uiCatalog.ID

    override fun inlineCatalogJson(): String = DailyFitnessA2uiCatalog.catalog.toJsonSchemaString()
}

