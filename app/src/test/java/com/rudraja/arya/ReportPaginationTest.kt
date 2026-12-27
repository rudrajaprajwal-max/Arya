package com.rudraja.arya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReportPaginationTest {
    @Test
    fun groupsCompleteShapedLinesWithoutSplittingALine() {
        val ranges = paginatePdfLines(listOf(0, 20, 40, 60, 80), listOf(20, 40, 60, 80, 100), 40f)
        assertEquals(listOf(0 to 40, 40 to 80, 80 to 100), ranges)
    }

    @Test
    fun keepsLineEndingExactlyAtPageBoundaryOnCurrentPage() {
        val ranges = paginatePdfLines(listOf(0, 24, 48), listOf(24, 48, 72), 48f)
        assertEquals(listOf(0 to 48, 48 to 72), ranges)
    }

    @Test
    fun returnsStableEmptyDocumentRange() {
        assertEquals(listOf(0 to 0), paginatePdfLines(emptyList(), emptyList(), 100f))
    }

    @Test
    fun rejectsLineTallerThanAvailablePageBody() {
        assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0), listOf(101), 100f)
        }
    }

    @Test
    fun rejectsUnorderedOrMalformedLineBounds() {
        assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0, 30), listOf(20, 25), 100f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(0, 20), listOf(20), 100f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            paginatePdfLines(listOf(10), listOf(10), 100f)
        }
    }
}
