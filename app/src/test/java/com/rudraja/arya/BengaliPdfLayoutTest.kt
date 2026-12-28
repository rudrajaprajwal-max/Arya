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
    fun createsBengaliConjunctLayoutAndPaginatesOnlyAtShapedLineBoundaries() {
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

        assertTrue("Bengali sample should produce visible lines", layout.lineCount > 1)
        assertEquals("StaticLayout must consume the complete sample", sample.length, layout.getLineEnd(layout.lineCount - 1))

        val tops = (0 until layout.lineCount).map(layout::getLineTop)
        val bottoms = (0 until layout.lineCount).map(layout::getLineBottom)
        val ranges = paginatePdfLines(tops, bottoms, 42f)

        assertTrue("Sample should span more than one PDF body page", ranges.size > 1)
        assertEquals(0, ranges.first().first)
        assertEquals(layout.getLineBottom(layout.lineCount - 1), ranges.last().second)
        ranges.zipWithNext().forEach { (current, next) ->
            assertEquals("Page ranges must meet at complete line boundaries", current.second, next.first)
        }
        ranges.forEach { (start, end) ->
            assertTrue("Each PDF range must have positive height", end > start)
            assertTrue("No shaped line may exceed the page body", end - start <= 42)
        }
    }

    @Test
    fun rejectsAnAvailablePageBodyThatCannotFitOneBengaliLine() {
        val sample = "ক্ষ জ্ঞ শ্র ত্র ক্ত"
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(sample, 0, sample.length, paint, 240)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .build()
        val lineHeight = layout.getLineBottom(0) - layout.getLineTop(0)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0), listOf(lineHeight), (lineHeight - 1).toFloat())
        }
    }
}
