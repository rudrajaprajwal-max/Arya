package com.rudraja.arya

import android.graphics.Paint
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BengaliPdfLayoutTest {
    @Test
    fun laysOutBengaliConjunctSampleAndConsumesEveryCharacter() {
        val sample = "বাংলা যুক্তাক্ষর পরীক্ষা: ক্ষ, জ্ঞ, শ্র, ত্র, ক্ত, ন্ত, ষ্ট, হ্ম। " +
            "রুদ্রজার বিস্তারিত জ্যোতিষ ও সংখ্যাতত্ত্ব রিপোর্ট। " +
            "এই অনুচ্ছেদটি একাধিক লাইনে বিভক্ত হবে, কিন্তু কোনো shaped line মাঝখান থেকে কাটা যাবে না।"
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 12f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(sample, 0, sample.length, paint, 180)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .setLineSpacing(3f, 1.12f)
            .build()

        // Robolectric's host font fallback may not provide Android's Bengali glyph
        // metrics, so this test verifies non-empty layout and complete consumption.
        // Real conjunct shaping remains a device/PDF visual acceptance check.
        assertTrue("Bengali sample should produce a layout line", layout.lineCount >= 1)
        assertEquals("StaticLayout must consume the complete sample", sample.length, layout.getLineEnd(layout.lineCount - 1))
    }

    @Test
    fun paginatesAtWholeShapedLineBoundariesAndRejectsOversizedLines() {
        // Synthetic line bounds make pagination deterministic even when the
        // Robolectric host does not have the Android Bengali font fallback.
        val tops = listOf(0, 20, 40, 60, 80)
        val bottoms = listOf(18, 38, 58, 78, 98)
        val pageHeight = 42f
        val ranges = paginatePdfLines(tops, bottoms, pageHeight)

        assertTrue("Multiple shaped lines should span multiple pages", ranges.size > 1)
        assertEquals(0, ranges.first().first)
        assertEquals(98, ranges.last().second)
        ranges.zipWithNext().forEach { (current, next) ->
            assertEquals("Page ranges must meet at complete line boundaries", current.second, next.first)
        }
        ranges.forEach { (start, end) ->
            assertTrue("Each PDF range must have positive height", end > start)
            assertTrue("No shaped line may exceed the page body", end - start <= pageHeight)
        }

        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0), listOf(18), 17f)
        }
    }

    @Test
    fun rejectsInvalidPaginationGeometry() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(emptyList(), emptyList(), Float.NaN)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0), emptyList(), 100f)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(10), listOf(10), 100f)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(20, 10), listOf(30, 40), 100f)
        }
    }

    @Test
    fun emptyReportBodyProducesOneEmptyBodyPageRange() {
        assertEquals(listOf(0 to 0), paginatePdfLines(emptyList(), emptyList(), 100f))
    }

}
