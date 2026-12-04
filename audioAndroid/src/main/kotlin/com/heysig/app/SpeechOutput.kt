package com.heysig.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

private val maleVoiceMarker = Regex("(^|[^a-z0-9])male($|[^a-z0-9])", RegexOption.IGNORE_CASE)

fun TextToSpeech.selectMaleEnglishVoice(): Boolean {
    val candidate = voices.orEmpty()
        .asSequence()
        .filter { it.locale.language == Locale.ENGLISH.language }
        .filter { voice ->
            (voice.features.orEmpty() + voice.name).any(maleVoiceMarker::containsMatchIn)
        }
        .sortedWith(
            compareBy<Voice>(
                { !it.locale.country.equals(Locale.US.country, ignoreCase = true) },
                { it.isNetworkConnectionRequired },
                { -it.quality }
            )
        )
        .firstOrNull() ?: return false
    return setVoice(candidate) == TextToSpeech.SUCCESS
}

fun watchSpeechParameters(prompt: Boolean): Bundle? =
    if(prompt) Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 0.55f)
    } else null
