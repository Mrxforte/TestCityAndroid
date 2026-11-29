package com.example.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Qalamjon700Test {
    @Test fun hasExactly700UniqueCombinations() {
        assertEquals(700, Qalamjon700.COUNT)
        assertEquals(700, Qalamjon700.presets.size)
        assertEquals(700, Qalamjon700.presets.map {
            Triple(it.emotion, it.gesture, it.rhythm)
        }.toSet().size)
        assertEquals((0 until 700).toList(), Qalamjon700.presets.map { it.id })
    }

    @Test fun mapsGreetingsToGreetingMotion() {
        val preset = Qalamjon700.forSpeech("Salom, men Qalamjon!", QalamjonMotion.TALK)
        assertEquals(Qalamjon700.Gesture.GREET, preset.gesture)
    }

    @Test fun mapsWritingToWritingMotion() {
        val preset = Qalamjon700.forSpeech("Endi doskaga yozamiz.", QalamjonMotion.WRITE)
        assertEquals(Qalamjon700.Gesture.WRITE, preset.gesture)
    }

    @Test fun mapsCelebrationToCelebrationMotion() {
        val preset = Qalamjon700.forSpeech("Ajoyib! To‘g‘ri!", QalamjonMotion.CELEBRATE)
        assertEquals(Qalamjon700.Gesture.CELEBRATE, preset.gesture)
    }

    @Test fun everyBeatHasAValidPreset() {
        QalamjonDemo.beats.forEach { beat ->
            assertTrue(Qalamjon700.forSpeech(beat.speech, beat.motion).id in 0 until 700)
        }
    }
}
