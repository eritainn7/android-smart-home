package com.example.app.sensors

import kotlin.math.sqrt

/**
 * Детектор тряски на акселерометре.
 *
 * Класс намеренно не зависит от Android API: значения ускорения передаются
 * из `SensorEventListener`, поэтому логику можно проверить обычным JUnit-тестом.
 *
 * Алгоритм: гравитация оценивается экспоненциальным сглаживанием, из сырых
 * значений вычитается её оценка — остаётся динамическое ускорение руки.
 * Если его модуль превышает порог, а с прошлого срабатывания прошёл cooldown,
 * тряска считается распознанной.
 */
class ShakeDetector(
    private val thresholdMs2: Float = DEFAULT_THRESHOLD_MS2,
    private val cooldownMs: Long = DEFAULT_COOLDOWN_MS,
) {
    private val gravity = FloatArray(3)
    private var calibrated = false
    private var lastShakeAt = 0L

    /** Сбрасывает состояние: нужно после паузы, чтобы старые значения не дали ложное срабатывание. */
    fun reset() {
        gravity.fill(0f)
        calibrated = false
        lastShakeAt = 0L
    }

    /**
     * @return true, если тряска распознана и переключатель должен сработать.
     */
    fun onAcceleration(x: Float, y: Float, z: Float, timestampMs: Long): Boolean {
        if (!calibrated) {
            gravity[0] = x
            gravity[1] = y
            gravity[2] = z
            calibrated = true
            return false
        }
        gravity[0] = LOW_PASS_ALPHA * gravity[0] + (1 - LOW_PASS_ALPHA) * x
        gravity[1] = LOW_PASS_ALPHA * gravity[1] + (1 - LOW_PASS_ALPHA) * y
        gravity[2] = LOW_PASS_ALPHA * gravity[2] + (1 - LOW_PASS_ALPHA) * z

        val dx = x - gravity[0]
        val dy = y - gravity[1]
        val dz = z - gravity[2]
        val linearAcceleration = sqrt(dx * dx + dy * dy + dz * dz)
        if (linearAcceleration < thresholdMs2) return false
        if (lastShakeAt != 0L && timestampMs - lastShakeAt < cooldownMs) return false

        lastShakeAt = timestampMs
        return true
    }

    companion object {
        /** ~1.2 g динамического ускорения: спокойное движение рукой порог не превышает. */
        const val DEFAULT_THRESHOLD_MS2 = 12f

        /** Не даёт одной тряске переключить палитру несколько раз подряд. */
        const val DEFAULT_COOLDOWN_MS = 900L

        private const val LOW_PASS_ALPHA = 0.8f
    }
}
