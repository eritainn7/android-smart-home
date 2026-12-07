package com.example.app.ui.voice

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Голосовой ввод через системный распознаватель речи ([RecognizerIntent]).
 *
 * Отдельное разрешение RECORD_AUDIO не нужно: распознавание выполняет другое
 * приложение (Google / системный сервис), а мы лишь получаем готовый текст.
 *
 * @return функция запуска распознавания; результат приходит в [onResult] одним
 *         из вариантов распознавания (для свободной формы — наиболее вероятный).
 */
@Composable
fun rememberVoiceRecognizer(
    prompt: String,
    onUnavailable: () -> Unit,
    onEmptyResult: () -> Unit,
    onResult: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    // Колбэки и подсказку держим в актуальном состоянии: возвращаемая лямбда
    // запоминается один раз и не должна «залипать» на значениях первого кадра.
    val currentPrompt by rememberUpdatedState(prompt)
    val currentOnUnavailable by rememberUpdatedState(onUnavailable)
    val currentOnEmptyResult by rememberUpdatedState(onEmptyResult)
    val currentOnResult by rememberUpdatedState(onResult)

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (spoken.isEmpty()) currentOnEmptyResult() else currentOnResult(spoken)
    }

    return remember {
        {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, currentPrompt)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            try {
                if (intent.resolveActivity(context.packageManager) == null) {
                    currentOnUnavailable()
                } else {
                    launcher.launch(intent)
                }
            } catch (_: ActivityNotFoundException) {
                currentOnUnavailable()
            }
        }
    }
}