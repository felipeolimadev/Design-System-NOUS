package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.spatial.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real A/B Reference surface; controlled synthetic opaque source only. */
@RunWith(AndroidJUnit4::class)
class RenderPlanStudyTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private fun review(dark: Boolean, name: String) {
        var host by mutableStateOf(true)
        var known by mutableStateOf(true)
        var reduced by mutableStateOf(false)
        var accelerated = false
        var plan: RenderPlan? = null
        var aMode: NousGlassMode? = null
        var bMode: NousGlassMode? = null
        val report = mutableListOf<String>()
        val observe: (RenderPlan) -> Unit = { plan = it }
        val bounds = BackdropRange(0f, 1f, 1f, 0L, 0L, true)
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = reduced, reduceMotion = true) {
                accelerated = LocalView.current.isHardwareAccelerated
                Column(Modifier.width(300.dp).background(NousColors.Canvas)
                    .padding(12.dp).testTag("render-plan-study"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (candidate in listOf(false, true)) {
                        Text(if (candidate) "B · Plano resolvido" else "A · Reference atual")
                        CompositionLocalProvider(LocalNousRenderPlanStudy provides candidate,
                            LocalNousRenderBackdrop provides if (known) bounds else null,
                            LocalNousRenderPlanObserver provides if (candidate) observe else null) {
                            val face: @Composable BoxScope.() -> Unit = {
                                SpatialReferenceOpticalSurface(SpatialMaterial.Frost,
                                    NousOpticalQuality.Balanced,
                                    Modifier.align(Alignment.Center).width(216.dp).height(68.dp),
                                    onModeResolved = { if (candidate) bMode = it else aMode = it }) {
                                    Text("Biblioteca", Modifier.align(Alignment.Center))
                                }
                            }
                            val stage = Modifier.fillMaxWidth().height(116.dp)
                            if (host) NousGlassHost(stage, background = {
                                Row(Modifier.fillMaxSize()) {
                                    Box(Modifier.weight(1f).fillMaxHeight().background(NousColors.Canvas))
                                    Box(Modifier.weight(1f).fillMaxHeight().background(NousColors.OliveSoft))
                                }
                            }, content = face) else Box(stage.background(NousColors.Canvas), content = face)
                        }
                    }
                }
            }
        }
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "nous-screenshots")
        check(dir.isDirectory || dir.mkdirs())
        fun capture(state: String, expected: Path) {
            ui.waitForIdle()
            ui.runOnIdle {
                val resolved = checkNotNull(plan)
                check(resolved.path == expected) { "$state: $resolved" }
                check(bMode == if (expected == Path.Glass) NousGlassMode.Optical else NousGlassMode.Solid)
                val observed = "unknown" // Callback reports requested branch, never internal GPU draw.
                report.add("$state quality=Balanced A=$aMode B=$bMode plan=${resolved.path} reason=${resolved.reason} observed=$observed")
            }
            val bitmap = ui.onNodeWithTag("render-plan-study").captureToImage().asAndroidBitmap()
            try {
                File(dir, "render-plan-$name-$state.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally { bitmap.recycle() }
        }
        ui.waitForIdle()
        val canSample = ui.runOnIdle { accelerated && Build.VERSION.SDK_INT >= 33 }
        capture("hosted", if (canSample) Path.Glass else Path.Solid)
        ui.runOnIdle { known = false }
        capture("unknown", Path.Solid)
        ui.runOnIdle { known = true; host = false }
        capture("nohost", Path.Solid)
        ui.runOnIdle { host = true; reduced = true }
        capture("reduced", Path.Solid)
        File(dir, "render-plan-$name.txt").writeText(report.joinToString("\n") + "\n")
    }

    @Test fun light() = review(false, "light")
    @Test fun dark() = review(true, "dark")
}
