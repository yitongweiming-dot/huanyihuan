package com.xinjing.kit

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * 真实发声：用系统 TTS 引擎念出呼吸提示与安慰语句（离线可用，不联网）。
 */
class Speaker(private val ctx: Context) {

    private var tts: TextToSpeech? = null
    private var ok = false
    var enabled = true

    fun init(onReady: (Boolean) -> Unit = {}) {
        if (tts != null) {
            onReady(ok)
            return
        }
        tts = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val t = tts
                if (t != null) {
                    val res = t.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    val good = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    if (good) {
                        t.setSpeechRate(0.92f)
                        t.setPitch(1.02f)
                        ok = true
                    } else {
                        ok = false
                    }
                }
            } else {
                ok = false
            }
            onReady(ok)
        }
    }

    fun speak(text: String) {
        if (!ok || !enabled || text.isBlank()) return
        val t = tts ?: return
        val id = "u" + System.currentTimeMillis()
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun add(text: String) {
        if (!ok || !enabled || text.isBlank()) return
        val t = tts ?: return
        val id = "a" + System.currentTimeMillis()
        t.speak(text, TextToSpeech.QUEUE_ADD, null, id)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            // ignore
        }
        tts = null
        ok = false
    }

    val available: Boolean get() = ok
}
