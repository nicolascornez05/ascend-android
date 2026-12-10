package com.ascend.app

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock

/** Short, low-volume interface tones. No audio files or network access required. */
object AscendAudio {
    private var tone: ToneGenerator? = null
    private var lastTypingAt = 0L

    private fun player(): ToneGenerator? = try {
        tone ?: ToneGenerator(AudioManager.STREAM_MUSIC, 18).also { tone = it }
    } catch (_: Exception) { null }

    fun navigation(enabled: Boolean) {
        if (!enabled) return
        player()?.startTone(ToneGenerator.TONE_PROP_BEEP, 38)
    }

    fun typing(enabled: Boolean) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastTypingAt < 115L) return
        lastTypingAt = now
        player()?.startTone(ToneGenerator.TONE_PROP_ACK, 22)
    }

    fun reward(enabled: Boolean) {
        if (!enabled) return
        player()?.startTone(ToneGenerator.TONE_PROP_PROMPT, 90)
    }

    fun release() {
        tone?.release()
        tone = null
    }
}
