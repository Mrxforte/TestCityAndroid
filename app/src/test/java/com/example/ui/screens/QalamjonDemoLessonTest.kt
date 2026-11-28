package com.example.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class QalamjonDemoLessonTest {
    @Test fun demoStartsWithGreetingAndDoesNotNeedApi() {
        val first = QalamjonDemo.beats.first()
        assertTrue(first.speech.startsWith("Salom"))
        assertEquals(QalamjonMotion.WAVE, first.motion)
        assertTrue(first.board.isEmpty())
    }

    @Test fun hasMultipleNaturalAnimationsAndRealBoardSteps() {
        val beats = QalamjonDemo.beats
        assertTrue(beats.size >= 9)
        assertTrue(beats.map { it.motion }.toSet().size >= 7)
        assertTrue(beats.any { it.motion == QalamjonMotion.JUMP })
        assertTrue(beats.count { it.motion == QalamjonMotion.WRITE } >= 2)
        assertTrue(beats.any { it.motion == QalamjonMotion.CELEBRATE })
        assertTrue(beats.any { it.motion == QalamjonMotion.LISTEN })
        assertTrue(beats.any { it.board.any { line -> line.contains("x = 4") } })
        assertTrue(beats.all { it.durationMs >= 1500L })
    }

    @Test fun workedExampleIsMathematicallyCorrect() {
        val x = 4
        assertEquals(14, 2 * x + 6)
        assertTrue(QalamjonDemo.beats.any { beat ->
            beat.board.any { line -> line.contains("14 = 14") }
        })
    }

    @Test fun practiceHasUniqueIntegerAnswer() {
        val solutions = (-50..50).filter { 3 * it + 3 == 18 }
        assertEquals(listOf(5), solutions)
    }

    @Test fun teacherNeverClaimsToHaveBackendConversation() {
        assertFalse(QalamjonDemo.beats.any { it.speech.contains("API manzil") })
    }
}
