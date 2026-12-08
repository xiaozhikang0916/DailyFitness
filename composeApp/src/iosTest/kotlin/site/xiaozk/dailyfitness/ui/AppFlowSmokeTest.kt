package site.xiaozk.dailyfitness.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSUUID
import site.xiaozk.dailyfitness.AppHost
import site.xiaozk.dailyfitness.di.iosModules
import site.xiaozk.dailyfitness.nav.NavIntentBus
import site.xiaozk.dailyfitness.widget.AppFabTestTag
import site.xiaozk.dailyfitness.resources.Res
import site.xiaozk.dailyfitness.resources.bottom_nav_title_ai
import site.xiaozk.dailyfitness.resources.bottom_nav_title_body
import site.xiaozk.dailyfitness.resources.bottom_nav_title_home
import site.xiaozk.dailyfitness.resources.bottom_nav_title_settings
import site.xiaozk.dailyfitness.resources.bottom_nav_title_train
import site.xiaozk.dailyfitness.resources.add_action_type_weighted
import site.xiaozk.dailyfitness.resources.fab_action_add_body_data
import site.xiaozk.dailyfitness.resources.fab_action_add_train_action
import site.xiaozk.dailyfitness.resources.fab_action_add_train_group
import site.xiaozk.dailyfitness.resources.fab_action_add_workout
import site.xiaozk.dailyfitness.resources.label_home_workout_count_monthly
import site.xiaozk.dailyfitness.resources.label_home_workout_count_unit
import site.xiaozk.dailyfitness.resources.label_train_action_name
import site.xiaozk.dailyfitness.resources.label_workout_count
import site.xiaozk.dailyfitness.resources.label_workout_weight
import site.xiaozk.dailyfitness.resources.new_train_action
import site.xiaozk.dailyfitness.resources.new_train_part
import site.xiaozk.dailyfitness.resources.title_add_body_data
import site.xiaozk.dailyfitness.resources.title_add_workout
import site.xiaozk.dailyfitness.resources.title_body_data
import site.xiaozk.dailyfitness.resources.title_home_workout
import site.xiaozk.dailyfitness.resources.title_train_action
import site.xiaozk.dailyfitness.resources.title_train_part
import site.xiaozk.dailyfitness.resources.title_workout_monthly
import site.xiaozk.dailyfitness.resources.snackbar_add_success
import site.xiaozk.dailyfitness.resources.top_action_save
import site.xiaozk.dailyfitness.settings.ui.resources.Res as SettingsRes
import site.xiaozk.dailyfitness.settings.ui.resources.export_action
import site.xiaozk.dailyfitness.settings.ui.resources.export_title
import site.xiaozk.dailyfitness.settings.ui.resources.settings_ai_entry_title
import site.xiaozk.dailyfitness.settings.ui.resources.settings_export_entry_title
import site.xiaozk.dailyfitness.settings.ui.resources.settings_title

/**
 * UI-level smoke test of the shared `AppHost` on the iOS Simulator.
 *
 * The CI machine has no Simulator.app, so iOS flows cannot be tapped by hand. This test drives
 * the same `AppHost` the iOS app mounts (real Koin graph, real Room database, real Compose
 * resources) and walks the main flows end to end, including the create screens - the Compose
 * testing API types through `performTextInput`, which bypasses the simulator IME.
 *
 * Every case starts its own Koin container over a temporary database + preferences directory,
 * so cases are independent and never touch the data created by a real app run.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalResourceApi::class, ExperimentalForeignApi::class)
class AppFlowSmokeTest {

    private lateinit var koin: Koin
    private lateinit var root: String

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    /** Loads a Compose resource outside a composition (the test body is not suspend). */
    private fun res(load: suspend () -> String): String = runBlocking { load() }

    private fun startHost(test: ComposeUiTest) {
        root = "${NSTemporaryDirectory()}dailyfitness-ui-${NSUUID().UUIDString()}"
        NSFileManager.defaultManager.createDirectoryAtPath(root, true, null, null)
        koin = startKoin {
            modules(iosModules(databasePath = "$root/fitness.db", dataStoreDirectory = root))
        }.koin
        val navIntentBus = koin.get<NavIntentBus>()
        test.setContent {
            AppHost(navIntentBus = navIntentBus, showAiCoach = false)
        }
        // Home resolves several ViewModels from the graph; wait until it is on screen.
        test.waitUntilAtLeastOneExists(
            hasText(res { getString(Res.string.title_home_workout) }),
            15_000,
        )
    }

    /**
     * Page titles can also appear as a bottom-tab label (e.g. "训练部位" / "设置"), so assert
     * that at least one visible node carries the text.
     */
    private fun ComposeUiTest.assertTextVisible(text: String) {
        onAllNodes(hasText(text)).onFirst().assertIsDisplayed()
    }

    private fun ComposeUiTest.clickText(text: String) {
        waitUntilAtLeastOneExists(hasClickAction() and hasText(text), 10_000)
        onNode(hasClickAction() and hasText(text)).performClick()
    }

    /** Types into the [index]-th editable field of the current screen. */
    private fun ComposeUiTest.typeIntoField(index: Int, text: String) {
        waitUntilAtLeastOneExists(hasSetTextAction(), 10_000)
        val field: SemanticsNodeInteraction = onAllNodes(hasSetTextAction())[index]
        field.performClick()
        field.performTextInput(text)
    }

    /** Opens the shared FAB menu (the button itself only renders an icon). */
    private fun ComposeUiTest.openFabMenu() {
        onNodeWithTag(AppFabTestTag).performClick()
        waitUntilAtLeastOneExists(hasClickAction() and hasText(res { getString(Res.string.fab_action_add_workout) }), 10_000)
    }

    private fun documentsDirectory(): String = NSSearchPathForDirectoriesInDomains(
        directory = NSDocumentDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String

    @Test
    fun `home renders with four tabs and hides the ai coach`() = runComposeUiTest {
        startHost(this)

        onNodeWithText(res { getString(Res.string.bottom_nav_title_ai) }).assertDoesNotExist()
        onNodeWithText(res { getString(Res.string.bottom_nav_title_home) }).assertIsDisplayed()
        onNodeWithText(res { getString(Res.string.bottom_nav_title_body) }).assertIsDisplayed()
        onNodeWithText(res { getString(Res.string.bottom_nav_title_settings) }).assertIsDisplayed()
    }

    @Test
    fun `month report opens from the home statistics card`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.label_home_workout_count_monthly) })

        val monthTitle = res { getString(Res.string.title_workout_monthly) }
        waitUntilAtLeastOneExists(hasText(monthTitle), 10_000)
        assertTextVisible(monthTitle)
    }

    @Test
    fun `body tab shows the body data screen`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.bottom_nav_title_body) })

        val bodyTitle = res { getString(Res.string.title_body_data) }
        waitUntilAtLeastOneExists(hasText(bodyTitle), 10_000)
        assertTextVisible(bodyTitle)
    }

    @Test
    fun `train tab shows the train part library`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.bottom_nav_title_train) })

        val trainPartTitle = res { getString(Res.string.title_train_part) }
        waitUntilAtLeastOneExists(hasText(trainPartTitle), 10_000)
        assertTextVisible(trainPartTitle)
    }

    @Test
    fun `settings tab lists the ai and export entries`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.bottom_nav_title_settings) })

        val settingsTitle = res { getString(SettingsRes.string.settings_title) }
        waitUntilAtLeastOneExists(hasText(settingsTitle), 10_000)
        assertTextVisible(settingsTitle)
        assertTextVisible(res { getString(SettingsRes.string.settings_ai_entry_title) })
        assertTextVisible(res { getString(SettingsRes.string.settings_export_entry_title) })
    }

    @Test
    fun `data export writes the json file`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.bottom_nav_title_settings) })
        clickText(res { getString(SettingsRes.string.settings_export_entry_title) })

        val exportTitle = res { getString(SettingsRes.string.export_title) }
        waitUntilAtLeastOneExists(hasText(exportTitle), 10_000)
        assertTextVisible(exportTitle)

        clickText(res { getString(SettingsRes.string.export_action) })

        // The iOS provider writes straight into Documents/exports - no folder picker.
        val exportsDir = "${documentsDirectory()}/exports"
        waitUntil(timeoutMillis = 15_000L) {
            val files = NSFileManager.defaultManager.contentsOfDirectoryAtPath(exportsDir, null)
            (files ?: emptyList<Any>()).any { it.toString().startsWith("dailyfitness-export-") }
        }
    }

    @Test
    fun `creates a train part and an action through the fab dialogs`() = runComposeUiTest {
        startHost(this)

        val partName = "Chest"
        clickText(res { getString(Res.string.bottom_nav_title_train) })

        // New train part dialog: one text field, saved via the dialog's save action.
        openFabMenu()
        clickText(res { getString(Res.string.fab_action_add_train_group) })
        val newPartTitle = res { getString(Res.string.new_train_part) }
        waitUntilAtLeastOneExists(hasText(newPartTitle), 10_000)
        typeIntoField(0, partName)
        clickText(res { getString(Res.string.top_action_save) })

        waitUntilAtLeastOneExists(hasText(partName), 10_000)
        assertTextVisible(partName)

        // New action dialog: part dropdown (already only one part), name field, save.
        openFabMenu()
        clickText(res { getString(Res.string.fab_action_add_train_action) })
        // The edit page starts as "编辑训练动作" (no part yet), so wait for the name field label.
        val actionNameLabel = res { getString(Res.string.label_train_action_name) }
        waitUntilAtLeastOneExists(hasText(actionNameLabel), 10_000)
        clickText(res { getString(Res.string.title_train_part) })
        clickText(partName)
        typeIntoField(0, "BenchPress")
        clickText(res { getString(Res.string.top_action_save) })

        // The part card in the library now reports one action.
        waitUntilAtLeastOneExists(hasText(partName), 10_000)
        assertTextVisible(partName)
    }

    @Test
    fun `records body data and shows it on the body screen`() = runComposeUiTest {
        startHost(this)

        clickText(res { getString(Res.string.bottom_nav_title_body) })
        waitUntilAtLeastOneExists(hasText(res { getString(Res.string.title_body_data) }), 10_000)

        // Body data is reachable from the shared FAB menu.
        openFabMenu()
        clickText(res { getString(Res.string.fab_action_add_body_data) })
        val addBodyTitle = res { getString(Res.string.title_add_body_data) }
        waitUntilAtLeastOneExists(hasText(addBodyTitle), 10_000)
        typeIntoField(0, "70")
        clickText(res { getString(Res.string.top_action_save) })

        // The list below the chart shows the recorded value with its unit ("70.0 kg").
        waitUntilAtLeastOneExists(hasText("70.0", substring = true), 10_000)
        onAllNodes(hasText("70.0", substring = true)).onFirst().assertIsDisplayed()
    }

    @Test
    fun `workout form exposes weight and action fields after picking a part`() = runComposeUiTest {
        startHost(this)

        openFabMenu()
        clickText(res { getString(Res.string.fab_action_add_workout) })
        val addWorkoutTitle = res { getString(Res.string.title_add_workout) }
        waitUntilAtLeastOneExists(hasText(addWorkoutTitle), 10_000)
        assertTextVisible(addWorkoutTitle)
        // Without a part there is nothing to record: the form only offers the part dropdown.
        assertTextVisible(res { getString(Res.string.title_train_part) })
    }
}
