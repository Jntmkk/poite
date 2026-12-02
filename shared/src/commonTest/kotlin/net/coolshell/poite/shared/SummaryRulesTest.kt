package net.coolshell.poite.shared

import net.coolshell.poite.shared.feature.summary.domain.VideoSummary
import net.coolshell.poite.shared.feature.summary.presentation.PageResult
import net.coolshell.poite.shared.feature.summary.presentation.appendPage
import net.coolshell.poite.shared.feature.summary.presentation.shouldCreateSingleVideoTask
import net.coolshell.poite.shared.feature.summary.presentation.submissionError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SummaryRulesTest {
    @Test fun appendsOnlyNewVideosWithoutDuplicates() {
        val first = (1..30).map { VideoSummary(id = "v$it", title = "视频 $it") }
        val next = PageResult((29..60).map { VideoSummary(id = "v$it", title = "视频 $it") }, true)
        val merged = appendPage(first, next) { it.id }
        assertEquals(60, merged.size)
        assertEquals(merged.map { it.id }.toSet().size, merged.size)
        assertEquals("v30", merged[29].id)
        assertEquals("v31", merged[30].id)
    }

    @Test fun singleVideoWithoutPartsCanSubmit() {
        assertTrue(shouldCreateSingleVideoTask(0, emptySet()))
        assertNull(submissionError(0, emptySet()))
        assertEquals("至少选择一个分 P", submissionError(2, emptySet()))
        assertNull(submissionError(2, setOf(1)))
    }
}
