package com.example.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizAnswerReviewTest {
    private val problem = SampleQuestion(
        subjectCode = "matematika",
        text = "2x + 6 = 14 tenglamani yeching.",
        options = listOf("3", "4", "5", "6"),
        correctOption = "B",
        explanation = "2x = 8. x = 4.",
        sourceBook = "Algebra",
        sourcePage = 7,
        distractorReasons = mapOf(
            "3" to "6 ni notogri kochirgansiz.",
            "C" to "2 ga bolishda xatoga yol qoyilgan."
        )
    )

    @Test fun wrongAnswerHasPreciseReasonAndCorrectChoice() {
        val review = QuizAnswerReview(1, problem, "A")
        assertFalse(review.isCorrect)
        assertEquals("3", review.selectedText)
        assertEquals("4", review.correctText)
        assertEquals("6 ni notogri kochirgansiz.", review.mistakeReason)
    }

    @Test fun correctAnswerDoesNotRequireDistractorReason() {
        val review = QuizAnswerReview(2, problem, "B")
        assertTrue(review.isCorrect)
        assertEquals("4", review.selectedText)
        assertNull(review.mistakeReason)
    }

    @Test fun reasonCanBeKeyedByLetterForBackwardCompatibility() {
        val review = QuizAnswerReview(3, problem, "C")
        assertEquals("2 ga bolishda xatoga yol qoyilgan.", review.mistakeReason)
    }

    @Test fun unknownReasonIsNotFabricated() {
        val review = QuizAnswerReview(4, problem, "D")
        assertNull(review.mistakeReason)
    }
}
