package com.threedollar.domain.ci

import org.junit.Assert.assertEquals
import org.junit.Test

class CiFailureCommentProbeTest {

    @Test
    fun intentionallyFailsToCheckPrFailureComment() {
        assertEquals("CI 실패 코멘트 확인용으로 일부러 실패", 1, 2)
    }
}
