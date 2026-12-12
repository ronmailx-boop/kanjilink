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
            engine.setSpeechRate(RATE)
            if (result >= TextToSpeech.LANG_AVAILABLE) State.Ready else State.NoVoice
        } else {
            State.NoVoice
        }
    }

    fun speak(text: String) = speakAll(listOf(text))

    /**
     * Reads [parts] one after another with a short pause between them, so each reading stands on its own.
     * A moment of silence goes first: some phones and Bluetooth headsets clip the first sound otherwise,
     * which turns a ka into a ga.
     */
    fun speakAll(parts: List<String>) {
        val engine = tts ?: return
        if (state != State.Ready || parts.isEmpty()) return
        engine.playSilentUtterance(LEAD_MS, TextToSpeech.QUEUE_FLUSH, "lead")
        parts.forEachIndexed { i, part ->
            if (i > 0) engine.playSilentUtterance(GAP_MS, TextToSpeech.QUEUE_ADD, "gap$i")
            engine.speak(part, TextToSpeech.QUEUE_ADD, null, "part$i")
        }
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
        /** A little slower than normal speech, for learners. */
        const val RATE = 0.85f
        const val LEAD_MS = 150L
        const val GAP_MS = 450L

        /** The readings the Listen button reads: up to two on and two kun, each once. */
        fun listenParts(on: List<String>, kun: List<String>): List<String> =
            (on.take(2) + kun.take(2)).map(::spoken).filter { it.isNotEmpty() }.distinct()

        /** Kana to read aloud: okurigana brackets and affix dashes removed (まな(ぶ) -> まなぶ). */
        fun spoken(reading: String): String = reading.filter { it != '-' && it != '(' && it != ')' && it != '.' }
    }
}

/** Provided by MainActivity; null in screenshots and tests, where no speaker button is shown. */
val LocalSpeaker = staticCompositionLocalOf<Speaker?> { null }
