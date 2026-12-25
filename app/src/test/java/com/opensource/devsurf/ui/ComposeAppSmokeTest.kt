package com.opensource.devsurf.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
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

    private fun vm(): AppViewModel = GlobalContext.get().get()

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
}
