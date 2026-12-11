package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ContentKitReviewTest {
    @get:Rule val ui = createAndroidComposeRule<ContentKitReviewActivity>()

    @Test fun contentRemainsAccessibleWithAndWithoutMedia() {
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "content-kit-review").apply { mkdirs() }
        val fixtures = listOf("illustration","crop-square","crop-standard","crop-wide","crop-portrait",
            "contain","loading","empty","unavailable")
        for (dark in listOf(false,true)) {
            ui.runOnIdle { ui.activity.darkTheme = dark }
            ui.waitForIdle()
            val theme = if (dark) "dark" else "light"
            for (fixture in fixtures) {
                val node = ui.onNodeWithTag("content-$fixture").performScrollTo().assertIsDisplayed()
                val bitmap = node.captureToImage().asAndroidBitmap()
                File(dir, "$theme-$fixture.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))
                }
                bitmap.recycle()
            }
            ui.onNodeWithContentDescription("Composição abstrata de folhas, círculo e linhas.")
                .performScrollTo().assertIsDisplayed()
            ui.onNodeWithContentDescription("Cena de teste com alvo central e marcadores nas bordas.")
                .performScrollTo().assertIsDisplayed()
            ui.onNodeWithText("Carregando conteúdo…").performScrollTo().assertIsDisplayed()
            ui.onNodeWithText("Nenhum item nesta coleção.").performScrollTo().assertIsDisplayed()
            ui.onNodeWithText("Imagem indisponível.").performScrollTo().assertIsDisplayed()
        }
        ui.onNodeWithText("Adicionar item").performScrollTo().assertHasClickAction()
            .assertHeightIsAtLeast(48.dp).performClick()
        ui.onNodeWithTag("content-added").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Tentar novamente").performScrollTo().assertHasClickAction()
            .assertHeightIsAtLeast(48.dp).performClick()
        ui.onNodeWithTag("content-retried").performScrollTo().assertIsDisplayed()
    }
}
