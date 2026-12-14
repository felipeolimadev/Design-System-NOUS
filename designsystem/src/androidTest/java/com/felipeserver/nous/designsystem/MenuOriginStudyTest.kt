package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import android.view.Choreographer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Native windows: capture the actual anchor and popup together, not a mock menu. */
@RunWith(AndroidJUnit4::class)
class MenuOriginStudyTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private fun review(dark: Boolean, key: String, stress: Boolean = false,
        morph: Boolean = false, polished: Boolean = false) {
        val prefix = if (polished) "menu-polished" else if (morph) "menu-morph" else "menu-origin"
        var candidate by mutableStateOf(morph)
        var physics by mutableStateOf(polished)
        var finish by mutableStateOf(false)
        var open by mutableStateOf(false)
        var selected = 0
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "nous-screenshots")
        check(directory.isDirectory || directory.mkdirs())
        ui.setContent {
            NousTheme(darkTheme = dark, reduceTransparency = true, reduceMotion = stress) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalNousMenuOriginStudy provides candidate,
                    LocalNousMenuMorphStudy provides physics,
                    LocalNousMenuPolishedStudy provides finish,
                    LocalDensity provides Density(density.density, if (stress) 2f else 1f),
                    LocalLayoutDirection provides if (stress) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Box(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding().padding(24.dp)) {
                        Column(Modifier.align(if (dark || stress) Alignment.BottomEnd else Alignment.TopStart)) {
                            Text("Biblioteca")
                            Spacer(Modifier.height(12.dp))
                            Box {
                                NousButton({ open = true }, Modifier.testTag("origin"), style = NousButtonStyle.Secondary) { Text("Ações") }
                                NousDropdownMenu(open, { open = false }) {
                                    for (label in listOf("Salvar", "Compartilhar", "Mover")) {
                                        DropdownMenuItem(text = { Text(label) }, onClick = { selected++; open = false })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        val anchor = ui.onNodeWithTag("origin").assertHeightIsAtLeast(48.dp)
        val first = ui.onNode(hasText("Salvar") and hasAnyAncestor(isPopup()) and hasClickAction())
        val frames = mutableListOf<Bitmap>()
        // Compose's virtual clock controls the animation, but the independent popup
        // window is presented by Android's real compositor. Idle alone is not a
        // presentation fence. Wait for real vsyncs without advancing the test clock.
        fun awaitPresentation() {
            val ready = CountDownLatch(1)
            instrumentation.runOnMainSync {
                val choreographer = Choreographer.getInstance()
                choreographer.postFrameCallback {
                    choreographer.postFrameCallback {
                        choreographer.postFrameCallback { ready.countDown() }
                    }
                }
            }
            check(ready.await(5, TimeUnit.SECONDS)) { "Android presentation barrier timed out" }
            instrumentation.waitForIdleSync()
        }
        fun snapshot(): Bitmap {
            ui.waitForIdle()
            if (morph) awaitPresentation()
            return checkNotNull(instrumentation.uiAutomation.takeScreenshot()).also { frames.add(it) }
        }
        fun save(name: String, bitmap: Bitmap) {
            File(directory, "$prefix-$key-$name.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        fun capture(name: String): Bitmap = snapshot().also { save(name, it) }
        // Ignore status/navigation bars and require a material difference in real display pixels.
        fun different(a: Bitmap, b: Bitmap): Boolean {
            check(a.width == b.width && a.height == b.height)
            val width = a.width
            val top = a.height / 20
            val height = a.height - 2 * top
            // Exact ARGB comparison, same crop and >200 threshold, O(width) Java
            // heap rather than two full-screen arrays (~18 MB on the CI AVD).
            val aa = IntArray(width)
            val bb = IntArray(width)
            var changed = 0
            for (y in top until top + height) {
                a.getPixels(aa, 0, width, 0, y, width, 1)
                b.getPixels(bb, 0, width, 0, y, width, 1)
                for (x in 0 until width) {
                    if (aa[x] != bb[x] && ++changed > 200) return true
                }
            }
            return false
        }
        anchor.performClick()
        first.assertIsDisplayed()
        capture("current")
        first.performClick()
        first.assertDoesNotExist()
        ui.runOnIdle { candidate = true; physics = morph; finish = polished; check(selected == 1) }
        ui.mainClock.autoAdvance = false
        try {
            val rest = capture("rest")
            anchor.performClick()
            // Three predeclared logical times, not retries of the whole test.
            // Keep every sample until both endpoints are available for comparison.
            val openingFrames = if (morph && !stress) {
                ui.mainClock.advanceTimeBy(32)
                ui.waitForIdle()
                first.assertExists()
                awaitPresentation()
                listOf(48L, 32L, 32L).mapIndexed { index, delta ->
                    ui.mainClock.advanceTimeBy(delta)
                    snapshot().also { save("opening-" + (80 + 32 * index), it) } to first.fetchSemanticsNode().size
                }
            } else {
                ui.mainClock.advanceTimeBy(if (morph) 128 else 64)
                listOf(snapshot() to if (morph) first.fetchSemanticsNode().size else null)
            }
            ui.mainClock.advanceTimeBy(1500)
            first.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
            val settledSize = first.fetchSemanticsNode().size
            val settled = capture("open")
            val opening = if (morph && !stress) {
                val actual = openingFrames.firstOrNull { (bitmap, _) ->
                    different(rest, bitmap) && different(bitmap, settled)
                }
                save("opening", (actual ?: openingFrames.last()).first)
                checkNotNull(actual) { "Opening: none of the three real frames differs from both endpoints" }
                check(openingFrames.all { it.second == settledSize }) {
                    "Menu action remeasured during morph"
                }
                actual.first
            } else openingFrames.single().first
            save("opening", opening)
            ui.runOnIdle { open = false }
            val closingFrames = if (morph && !stress) {
                listOf(80L, 32L, 32L).mapIndexed { index, delta ->
                    ui.mainClock.advanceTimeBy(delta)
                    snapshot().also { save("closing-" + (80 + 32 * index), it) }
                }
            } else {
                ui.mainClock.advanceTimeBy(if (morph) 112 else 48)
                listOf(snapshot())
            }
            ui.mainClock.advanceTimeBy(1500)
            first.assertDoesNotExist()
            val restored = capture("restored")
            val closing = if (morph && !stress) {
                val actual = closingFrames.firstOrNull {
                    different(settled, it) && different(it, restored)
                }
                save("closing", actual ?: closingFrames.last())
                checkNotNull(actual) { "Closing: none of the three real frames differs from both endpoints" }
            } else closingFrames.single()
            save("closing", closing)
            anchor.performClick()
            ui.mainClock.advanceTimeBy(1500)
            check(first.fetchSemanticsNode().size == settledSize)
            first.performClick()
            ui.mainClock.advanceTimeBy(1500)
            first.assertDoesNotExist()
            ui.runOnIdle { check(selected == 2) }
        } finally {
            ui.mainClock.autoAdvance = true
            frames.forEach(Bitmap::recycle)
        }
    }

    @Test fun light() = review(false, "light")
    @Test fun dark() = review(true, "dark")
    @Test fun rtlLargeTextReducedMotion() = review(false, "rtl200", true)
    @Test fun morphLight() = review(false, "light", morph = true)
    @Test fun morphDark() = review(true, "dark", morph = true)
    @Test fun morphRtlLargeTextReducedMotion() = review(false, "rtl200", stress = true, morph = true)
    @Test fun polishedLight() = review(false, "light", morph = true, polished = true)
    @Test fun polishedDark() = review(true, "dark", morph = true, polished = true)
    @Test fun polishedRtlLargeTextReducedMotion() = review(false, "rtl200", stress = true, morph = true, polished = true)

    @Test fun longMenuReachesLastActionAtAllCorners() = longMenu(false)
    @Test fun morphLongMenuReachesLastActionAtAllCorners() = longMenu(true)

    @Test fun polishedLongMenuReachesLastActionAtAllCorners() = longMenu(true, true)

    private fun longMenu(morph: Boolean, polished: Boolean = false) {
        val corners = listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)
        var corner by mutableStateOf(corners.first())
        var direction by mutableStateOf(LayoutDirection.Ltr)
        var actions = 0
        ui.setContent {
            NousTheme(reduceTransparency = true) {
                CompositionLocalProvider(LocalLayoutDirection provides direction, LocalNousMenuOriginStudy provides true,
                    LocalNousMenuMorphStudy provides morph, LocalNousMenuPolishedStudy provides polished) {
                    var expanded by remember { mutableStateOf(false) }
                    Box(Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp)) {
                        Box(Modifier.align(corner)) {
                            NousButton({ expanded = true }, Modifier.testTag("corner")) { Text("Ações") }
                            NousDropdownMenu(expanded, { expanded = false }) {
                                for (index in 1..20) {
                                    DropdownMenuItem(text = { Text("Opção $index") }, onClick = {
                                        check(index == 20); actions++; expanded = false
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        val last = ui.onNode(hasText("Opção 20") and hasAnyAncestor(isPopup()) and hasClickAction())
        for (dir in listOf(LayoutDirection.Ltr, LayoutDirection.Rtl)) for (position in corners) {
            ui.runOnIdle { direction = dir; corner = position }
            ui.onNodeWithTag("corner").performClick()
            last.performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
            val node = last.fetchSemanticsNode()
            check(node.boundsInRoot.height + 1f >= node.size.height &&
                node.boundsInRoot.width + 1f >= node.size.width)
            last.performClick()
            last.assertDoesNotExist()
        }
        ui.runOnIdle { check(actions == 8) }
    }
}
