package com.xinjing.kit

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * 离线语音包：音频随 APK 一起安装，不依赖系统 TTS，断网、静音模式外都能出声。
 * 用 SoundPool 预加载，呼吸引导的延迟只有几十毫秒。
 */
class VoicePlayer(private val ctx: Context) {

    private val pool: SoundPool
    private val ids = HashMap<String, Int>()
    private var streams = ArrayList<Int>()
    var enabled = true
    var ready = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        pool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(attrs)
            .build()

        CLIPS.forEach { (key, path) ->
            try {
                val fd = ctx.assets.openFd("voice/" + path)
                ids[key] = pool.load(fd, 1)
                fd.close()
            } catch (e: Exception) {
                // 缺文件就不发这个音
            }
        }
        pool.setOnLoadCompleteListener { _, _, _ ->
            ready = true
        }
    }

    /** 严格单声道：播新的之前先掐掉旧的，绝不叠音、绝不排队。 */
    fun play(key: String) {
        if (!enabled) return
        stop()
        val id = ids[key] ?: return
        val st = pool.play(id, 1.0f, 1.0f, 1, 0, 1.0f)
        if (streams.size > 3) streams.clear()
        if (st != 0) streams.add(st)
    }

    fun stop() {
        try {
            streams.forEach { pool.stop(it) }
        } catch (e: Exception) {
            // ignore
        }
        streams.clear()
    }

    fun release() {
        try {
            pool.release()
        } catch (e: Exception) {
            // ignore
        }
    }

    companion object {
        /** 相位文案 → 音频键 */
        val CLIPS = mapOf(
            "inhale" to "inhale.wav",
            "hold" to "hold.wav",
            "exhale" to "exhale.wav",
            "sigh" to "sigh.wav",
            "start" to "c2.wav",
            "done" to "done.wav",
            "c1" to "c1.wav",
            "c2" to "c2.wav",
            "c3" to "c3.wav",
            "c4" to "c4.wav"
        )

        val COMFORT = listOf("c1", "c2", "c3", "c4")

        fun keyForLabel(label: String, kind: String): String = when {
            label.contains("再吸") || label.contains("第一口") -> "sigh"
            label.contains("呼") -> "exhale"
            label.contains("屏") || label.contains("停") -> "hold"
            label.contains("吸") -> "inhale"
            kind == "in" -> "inhale"
            kind == "out" -> "exhale"
            else -> "hold"
        }
    }
}
