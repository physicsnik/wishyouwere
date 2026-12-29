package com.wishyouwere.app.game

import android.media.AudioManager
import android.media.ToneGenerator

object AudioEffects {
    private var toneGen: ToneGenerator? = null

    private fun getToneGen(): ToneGenerator? {
        if (toneGen == null) {
            runCatching {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
            }
        }
        return toneGen
    }

    fun playPinDropSfx() {
        getToneGen()?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
    }

    fun playCardFlipSfx() {
        getToneGen()?.startTone(ToneGenerator.TONE_PROP_PROMPT, 40)
    }

    fun playPostmarkStampSfx() {
        getToneGen()?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 60)
    }

    fun playAchievementSfx() {
        getToneGen()?.startTone(ToneGenerator.TONE_PROP_ACK, 80)
    }
}
