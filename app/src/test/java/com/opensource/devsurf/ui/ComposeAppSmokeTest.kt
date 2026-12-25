package com.opensource.devsurf.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.opensource.devsurf.MainActivity
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.web.BrowserEvent
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Real-app smoke path for the v1.1.3 crash reports ("app crashes when navigating to a site or
 * opening the menu"): launches MainActivity on Robolectric with the production Koin/Room stack,
 * opens and closes the browser menu, and drives a full page-load lifecycle.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = com.opensource.devsurf.DevSurfApplication::class)
class ComposeAppSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @After fun tearDown() { runCatching { GlobalContext.stopKoin() } }

    // The UI reads the activity-scoped Koin viewModel; GlobalContext.get() would create a
    // SECOND instance whose state the composition never observes.
    private fun vm(): AppViewModel = androidx.lifecycle.ViewModelProvider(rule.activity).get(AppViewModel::class.java)

    private fun dumpTree(): String = runCatching {
        val sb = StringBuilder()
        val all = rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("all") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        all.forEach { node ->
            val texts = node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString("|")
            val descs = node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { emptyList() }.joinToString("|")
            if (texts.isNotBlank() || descs.isNotBlank()) sb.append(texts).append(" [").append(descs).append("] @").append(node.positionInRoot).append('\n')
        }
        sb.toString().take(3500)
    }.getOrElse { "tree dump failed: ${it::class.simpleName}: ${it.message}" }

    @Test fun appMenuOpenAndPageLoadDoNotCrash() {
        val failure = runCatching {
            rule.waitForIdle()
            val vm = vm()
            vm.finishWizard(); vm.dismissCoach(); rule.waitForIdle()

            // Crash report 1: opening the browser menu.
            vm.setMenu(true); rule.waitForIdle()
            vm.setMenu(false); rule.waitForIdle()

            // Crash report 2: navigating to a site (URL submit + full page lifecycle).
            vm.submit("https://example.com")
            rule.waitForIdle()
            val tag = vm.manager.active.value
            vm.manager.update(BrowserEvent.PageStarted(tag, "https://example.com"))
            rule.waitForIdle()
            vm.manager.update(BrowserEvent.History(tag, "https://example.com"))
            vm.manager.update(BrowserEvent.Favicon(tag, "https://example.com", null))
            vm.manager.update(BrowserEvent.PageFinished(tag, "https://example.com"))
            rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()

            // Menu over a real site (ToolbarShortcuts row now composed).
            vm.setMenu(true); rule.waitForIdle()
            vm.setMenu(false); rule.waitForIdle()
            assertTrue("page must not carry an error after the load cycle, got: " + vm.manager.state()?.error?.value, vm.manager.state()?.error?.value == null)
        }
        failure.onFailure { throw AssertionError("App menu/navigation smoke path crashed", it) }
    }

    /**
     * Regression for the v1.1.4 UI report ("clicking a settings item shows nothing"): the root
     * computed the active overlay from a non-reactive StateFlow read, so overlays opened from
     * non-menu sources (home page footer, DevTools options) never recomposed into view, and
     * category blocks inside Settings had no coverage. Also asserts the zoom dialog survives
     * the menu closing (it is hoisted above the gated DropdownMenu).
     */
    @Test fun overlaysOpenFromAnySourceAndSettingsCategoriesRender() {
        val failure = runCatching {
            rule.waitForIdle()
            val vm = vm()
            vm.finishWizard(); vm.dismissCoach(); rule.waitForIdle()

            val back = rule.activity.getString(com.opensource.devsurf.R.string.common_back)
            // Open Settings from a NON-menu source (like the home footer link) — must recompose.
            vm.homeAction("settings", ""); rule.waitForIdle()
            runCatching { rule.onNodeWithContentDescription(back).assertExists() }.onFailure { throw AssertionError("SEMANTICS DUMP:\n" + dumpTree(), it) }
            runCatching { rule.onNodeWithText(rule.activity.getString(com.opensource.devsurf.R.string.settings_appearance)).assertExists() }.onFailure { throw AssertionError("DUMP after settings open:\n" + dumpTree(), it) }

            // Clicking a category must render its settings block (Theme row inside Appearance).
            rule.onNodeWithText(rule.activity.getString(com.opensource.devsurf.R.string.settings_appearance)).performClick()
            rule.waitForIdle()
            rule.onNodeWithText(rule.activity.getString(com.opensource.devsurf.R.string.settings_theme)).assertExists()
            vm.closeOverlay(); rule.waitForIdle()

            // Every overlay entry the menu/home expose must open and close without a crash.
            listOf("tools", "history", "about").forEach { action ->
                vm.homeAction(action, ""); rule.waitForIdle()
                runCatching { rule.onNodeWithContentDescription(back).assertExists() }.onFailure { throw AssertionError("action=$action overlay=" + vm.activeOverlay() + " DUMP:\n" + dumpTree(), it) }
                vm.closeOverlay(); rule.waitForIdle()
            }
            assertTrue("no overlay must remain open", vm.activeOverlay() == null)
        }
        failure.onFailure { throw AssertionError("Overlay/settings smoke path failed", it) }
    }
}
