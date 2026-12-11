package com.felipeserver.nous.spatial.sample

import android.content.res.Resources
import android.graphics.Paint
import android.graphics.Typeface
import org.junit.Assert.assertTrue

/** Native font measurement of bundled Manrope versus the system monospace.
 * Not a substitute for Compose layout, localized alignment or visual review. */
internal object TechnicalNumeralChecks {
    private val samples = listOf("ISO 100", "ISO 800", "EV −0,3", "EV +1.7",
        "1/250 s", "1/1000 s", "4,2 GB", "62%", "−12.5%", "25 °C", "12 µm")

    fun verify(resources: Resources) {
        val base = resources.getFont(com.felipeserver.nous.designsystem.R.font.nous_manrope)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 48f }
        fun measure(name: String, face: Typeface, features: String?, equalDigits: Boolean) {
            paint.typeface = face
            paint.fontFeatureSettings = features
            val widths = ('0'..'9').map { paint.measureText(it.toString()) }
            val spread = widths.maxOrNull()!! - widths.minOrNull()!!
            assertTrue("$name invalid advances", widths.all { it.isFinite() && it > 0f })
            if (equalDigits) assertTrue("$name unequal digit advances: $widths", spread <= 0.15f)
            assertTrue("$name invalid sample", samples.all { paint.measureText(it).let { w -> w.isFinite() && w > 0f } })
            println("NOUS_TECHNICAL_NUMERALS $name widths=$widths spread=$spread")
        }
        for (weight in listOf(400,500,600,700)) {
            val face = Typeface.create(base, weight, false)
            measure("manrope-$weight-default", face, null, false)
            measure("manrope-$weight-tnum", face, "'tnum' 1", true)
        }
        measure("native-monospace", Typeface.MONOSPACE, null, true)
    }
}
