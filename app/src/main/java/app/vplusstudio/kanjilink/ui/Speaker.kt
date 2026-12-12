package app.vplusstudio.kanjilink.ui

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

/**
 * Reads Japanese aloud with the phone's own text-to-speech engine: offline, no account, nothing sent anywhere.
 * When the phone has no Japanese voice, [state] is [State.NoVoice] and the card offers to install one.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    enum class State { Loading, Ready, NoVoice }

    var state by mutableStateOf(State.Loading)
        private set

    private val tts: TextToSpeech? = try {
        TextToSpeech(context.applicationContext, this)
    } catch (e: Exception) {
        Log.w("Kanjilink", "text-to-speech unavailable", e)
        state = State.NoVoice
        null
    }

    override fun onInit(status: Int) {
        val engine = tts
        state = if (status == TextToSpeech.SUCCESS && engine != null) {
            val result = engine.setLanguage(Locale.JAPANESE)
            if (result >= TextToSpeech.LANG_AVAILABLE) State.Ready else State.NoVoice
        } else {
            State.NoVoice
        }
    }

    fun speak(text: String) {
        if (state == State.Ready) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kanjilink")
    }

    /** Opens the phone's screen for downloading text-to-speech voices. */
    fun installVoice(context: Context) {
        try {
            context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Log.w("Kanjilink", "no voice installer", e)
        }
    }

    fun shutdown() {
        tts?.shutdown()
    }

    companion object {
        /** Kana to read aloud: okurigana brackets and affix dashes removed (まな(ぶ) -> まなぶ). */
        fun spoken(reading: String): String = reading.filter { it != '-' && it != '(' && it != ')' && it != '.' }
    }
}

/** Provided by MainActivity; null in screenshots and tests, where no speaker button is shown. */
val LocalSpeaker = staticCompositionLocalOf<Speaker?> { null }
