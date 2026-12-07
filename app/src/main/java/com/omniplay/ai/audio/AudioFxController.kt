package com.omniplay.ai.audio

import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.util.Log

class AudioFxController {

    companion object {
        private const val TAG = "AudioFx"
    }

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var sessionId: Int = 0
    private var masterEnabled: Boolean = true

    val isReady: Boolean get() = equalizer != null && bassBoost != null

    // जब भी म्यूजिक प्लेयर का साउंड सेशन बदलेगा, यह फंक्शन अपने आप चलेगा
    @Synchronized
    fun onAudioSessionChanged(newId: Int) {
        if (newId <= 0 || newId == AudioManager.ERROR) {
            Log.w(TAG, "Invalid sessionId=$newId")
            return
        }
        if (newId == sessionId && equalizer != null) return
        
        Log.d(TAG, "Re-init: $sessionId -> $newId")
        releaseInternal()
        
        try {
            equalizer = Equalizer(0, newId).apply { enabled = masterEnabled }
            bassBoost = BassBoost(0, newId).apply { enabled = masterEnabled }
            sessionId = newId
            Log.d(TAG, "AudioFX ready: $newId")
        } catch (e: Exception) {
            Log.e(TAG, "Init failed", e)
            releaseInternal()
        }
    }

    // इफ़ेक्ट्स को चालू या बंद करने के लिए
    @Synchronized
    fun setEnabled(enabled: Boolean) {
        masterEnabled = enabled
        runCatching { equalizer?.enabled = enabled }
        runCatching { bassBoost?.enabled = enabled }
    }

    // इक्वलाइज़र के बैंड सेट करने के लिए
    @Synchronized
    fun setBandLevel(band: Short, level: Short) {
        runCatching { equalizer?.setBandLevel(band, level) }
    }

    // बास (Bass) की तीव्रता सेट करने के लिए
    @Synchronized
    fun setBassStrength(strength: Short) {
        runCatching { bassBoost?.setStrength(strength) }
    }

    // मेमोरी फ्री करने के लिए
    @Synchronized
    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        runCatching { equalizer?.enabled = false }
        runCatching { bassBoost?.enabled = false }
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        sessionId = 0
    }
}
