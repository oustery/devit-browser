package com.opensource.devsurf.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.opensource.devsurf.MainActivity
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsTab
import com.opensource.devsurf.vm.Overlay
import com.opensource.devsurf.web.BrowserEvent
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Design-system visual verification: composes the reworked screens with seeded data and
 * captures real PNGs (Robolectric native graphics) into download/preview for review.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = com.opensource.devsurf.DevSurfApplication::class, qualifiers = "w411dp-h891dp-night")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DesignScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @After fun tearDown() { runCatching { GlobalContext.stopKoin() } }

    private fun vm(): AppViewModel = androidx.lifecycle.ViewModelProvider(rule.activity).get(AppViewModel::class.java)
    // DevTools state is fed from the event bus by the ComposeApp wiring coordinators.
    private val koinBus: com.opensource.devsurf.web.BrowserBus = GlobalContext.get().get()

    private fun save(name: String) {
        val dir = File(System.getProperty("devsurf.preview.dir", System.getProperty("java.io.tmpdir") + "/devsurf-preview")).apply { mkdirs() }
        // Main screen: draw the activity window into a bitmap (captureToImage's forced redraw
        // is flaky under Robolectric once overlays are open). Dialog/popup windows live in
        // their own roots and are captured separately, best-effort.
        val decor = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(decor.width.coerceAtLeast(1), decor.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        decor.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 92, it) }
        runCatching {
            val popup = rule.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes().filter { it.size.height > 60 && it.size.height < decor.height }.minByOrNull { it.size.height }
            if (popup != null) {
                val extra = rule.onNode(androidx.compose.ui.test.isRoot().and(androidx.compose.ui.test.SemanticsMatcher("id=${popup.id}") { it.id == popup.id })).captureToImage().asAndroidBitmap()
                FileOutputStream(File(dir, "${name}_popup.png")).use { extra.compress(Bitmap.CompressFormat.PNG, 92, it) }
            }
        }
    }

    private fun req(id: Long, url: String, method: String, status: Int, type: String, size: Long, duration: Long, ws: Boolean = false, failed: Boolean = false) =
        NetworkRequest(id = id, url = url, method = method, status = status, type = type, size = size, duration = duration, ws = ws, failed = failed)

    @Test fun captureReworkedScreens() {
        val failure = runCatching {
            rule.waitForIdle()
            val vm = vm()
            // Dismiss onboarding through its own buttons — the same path a user takes.
            rule.onNodeWithText(rule.activity.getString(com.opensource.devsurf.R.string.wizard_skip)).performClick()
            rule.waitForIdle()
            val gotIt = rule.activity.getString(com.opensource.devsurf.R.string.coach_got_it)
            runCatching { rule.onNodeWithText(gotIt).performClick() }.onFailure {
                val texts = rule.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes().flatMap { n -> n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() } }
                throw AssertionError("coach missing; texts=$texts", it)
            }
            rule.waitForIdle()
            val tag = vm.manager.active.value
            save("01_home")

            // Seed traffic for the redesigned Network Lab.
            listOf(
                req(1, "https://www.google.com/search?q=devsurf", "GET", 200, "document", 41000, 542),
                req(2, "https://www.google.com/logos/doodles/christmas.png", "GET", 200, "png", 9400, 130),
                req(3, "https://www.google.com/images/searchbox.png", "GET", 200, "webp", 2300, 142),
                req(4, "https://www.google.com/async/folsrch", "GET", 200, "text/plain", 512, 542),
                req(5, "https://www.google.com/gen_204?s=w", "POST", 204, "ping", 0, 91),
                req(6, "https://www.google.com/client_204?attn", "POST", 0, "ping", 0, 120, failed = true)
            ).forEach { koinBus.emit(BrowserEvent.Network(tag, it)) }
            vm.openOverlay(Overlay.NetworkLab); rule.waitForIdle()
            save("02_networklab_http")

            vm.devtools.setPaused(true); rule.waitForIdle()
            save("03_networklab_paused")
            vm.devtools.setPaused(false)

            // WebSocket tab (empty state card).
            rule.onNodeWithText("WebSocket").performClick()
            rule.waitForIdle()
            save("04_networklab_ws_empty")

            // DevTools sheet: console with counts.
            koinBus.emit(BrowserEvent.Console(tag, "error", "Access to XMLHttpRequest at 'https://api.example.com' from origin 'https://www.google.com' has been blocked by CORS policy"))
            koinBus.emit(BrowserEvent.Console(tag, "warn", "The 'position-visibility' anchors-visible value has been deprecated. Please use the singular 'anchor-visible' instead."))
            koinBus.emit(BrowserEvent.Console(tag, "log", "[DevSurf] page loaded in 542 ms"))
            vm.closeOverlay(); rule.waitForIdle()
            vm.devtools.setTab(DevToolsTab.CONSOLE); rule.waitForIdle()
            save("05_devtools_console")

            vm.devtools.setTab(DevToolsTab.NETWORK); rule.waitForIdle()
            save("06_devtools_network")

            // Elements: seeded DOM with attributes → syntax colors.
            val dom = """{"id":"0","tag":"html","attributes":{"itemscope":"","lang":"ru"},"childCount":2,"children":[
                {"id":"0.0","tag":"head","childCount":1,"children":[
                    {"id":"0.0.0","tag":"meta","attributes":{"charset":"UTF-8"}},
                    {"id":"0.0.1","tag":"meta","attributes":{"name":"viewport","content":"width=device-width"}},
                    {"id":"0.0.2","tag":"title","text":"DevSurf — explore, inspect, browse"}
                ]},
                {"id":"0.1","tag":"body","attributes":{"class":"page"},"childCount":1,"children":[
                    {"id":"0.1.0","tag":"main","attributes":{"id":"app"},"text":"Explore, inspect, browse."}
                ]}
            ]}"""
            vm.devtools.updateDOMTree(tag, dom)
            vm.devtools.toggleExpanded("0.0") // "0" starts expanded by default
            rule.waitForIdle()
            vm.devtools.setTab(DevToolsTab.ELEMENTS); rule.waitForIdle()
            save("07_devtools_elements")
            vm.devtools.setOpen(false); rule.waitForIdle()

            // Browser menu.
            vm.setMenu(true); rule.waitForIdle()
            save("08_menu")
            vm.setMenu(false); rule.waitForIdle()

            vm.openOverlay(Overlay.Settings); rule.waitForIdle()
            save("09_settings")
            vm.closeOverlay(); rule.waitForIdle()
        }
        failure.onFailure { throw AssertionError("Design screenshot capture failed", it) }
    }
}
