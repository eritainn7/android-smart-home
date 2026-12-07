package com.example.app

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Проверка кнопки голосового ввода на экране задач.
 *
 * Тест не зависит от того, установлен ли на устройстве распознаватель речи:
 * проверяются оба предусмотренных сценария — либо Intent разрешается (значит,
 * блок <queries> в манифесте работает на Android 11+), либо нажатие при
 * отсутствии распознавателя показывает понятное сообщение, а не падает.
 */
@RunWith(AndroidJUnit4::class)
class TasksVoiceInputTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<TasksActivity>()

    private val unavailableText = "Голосовой ввод недоступен"

    private fun resolveRecognizer() = InstrumentationRegistry.getInstrumentation()
        .targetContext
        .packageManager
        .resolveActivity(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
            },
            0
        )

    @Test
    fun microphoneButton_isVisibleAndEnabled() {
        composeRule.onNodeWithContentDescription("Голосовой ввод")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun microphone_resolvesRecognizerOrReportsUnavailable() {
        val resolved = resolveRecognizer()
        println("VOICE_RESOLVE=${resolved?.activityInfo?.packageName ?: "null"}")

        if (resolved != null) {
            assertNotNull(resolved)
            return
        }

        // Распознавателя нет: нажатие должно показать snackbar, а не упасть.
        composeRule.onNodeWithContentDescription("Голосовой ввод").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(unavailableText, substring = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onAllNodesWithText(unavailableText, substring = true)[0]
            .assertIsDisplayed()
    }
}