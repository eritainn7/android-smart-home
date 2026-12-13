package com.example.app

import com.example.app.sensors.ShakeDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверка детектора тряски: порог, cooldown и отсутствие ложных срабатываний. */
class ShakeDetectorTest {

    private val g = 9.81f // ускорение свободного падения, м/с²

    @Test
    fun firstSample_onlyCalibrates() {
        val detector = ShakeDetector()
        assertFalse(detector.onAcceleration(0f, 0f, g, 0L))
    }

    @Test
    fun steadyDevice_neverTriggers() {
        val detector = ShakeDetector()
        var timestamp = 0L
        repeat(50) {
            timestamp += 20
            assertFalse(detector.onAcceleration(0.2f, -0.1f, g, timestamp))
        }
    }

    @Test
    fun sharpJolt_triggersShake() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, g, 0L)
        assertTrue(detector.onAcceleration(25f, 0f, g, 20L))
    }

    @Test
    fun repeatedJoltWithinCooldown_isIgnored() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, g, 0L)
        assertTrue(detector.onAcceleration(25f, 0f, g, 100L))
        assertFalse(detector.onAcceleration(-25f, 0f, g, 300L))
    }

    @Test
    fun secondJoltAfterCooldown_triggersAgain() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, g, 0L)
        assertTrue(detector.onAcceleration(25f, 0f, g, 100L))
        assertFalse(detector.onAcceleration(-25f, 0f, g, 500L))
        assertTrue(detector.onAcceleration(25f, 0f, g, 1500L))
    }

    @Test
    fun reset_returnsToCalibrationState() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, g, 0L)
        assertTrue(detector.onAcceleration(25f, 0f, g, 100L))

        detector.reset()
        // После reset первый сэмпл снова только калибрует и не переключает палитру.
        assertFalse(detector.onAcceleration(25f, 0f, g, 200L))
    }

    @Test
    fun zeroGravityFreeFall_doesNotTrigger() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, g, 0L)
        var timestamp = 0L
        repeat(20) {
            timestamp += 20
            assertFalse(detector.onAcceleration(0f, 0f, 0f, timestamp))
        }
    }
}
