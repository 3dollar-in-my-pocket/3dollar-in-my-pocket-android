package com.threedollar.domain.ci

import org.junit.Assert.assertEquals
import org.junit.Test

class CiFailureCommentProbeTest {

    @Test
    fun intentionallyFailsToCheckPrFailureComment() {
        assertEquals("CI 다시 통과 코멘트 확인용으로 고침", 1, 1)
    }
}
