package com.arpit.fakecall.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.arpit.fakecall.model.CallerIdAnnouncementMode
import com.arpit.fakecall.model.VoiceScriptPreset
import java.util.Locale

class FakeCallAudioManager(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var ringtone: Ringtone? = null
    private var mediaPlayer: MediaPlayer? = null
    private var ringbackTone: ToneGenerator? = null
    private var tts: TextToSpeech? = null
    private var announceTts: TextToSpeech? = null
    private var ttsReady = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var voiceRunnable: Runnable? = null

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun startRinging(
        vibrateEnabled: Boolean = true,
        callerName: String = "",
        announcementMode: CallerIdAnnouncementMode = CallerIdAnnouncementMode.NEVER
    ) {
        stopRinging()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ringtone = RingtoneManager.getRingtone(context, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
                play()
            }
        }
        if (vibrateEnabled) {
            runCatching {
                val pattern = longArrayOf(0L, 900L, 1100L)
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            }
        }

        // Google Phone Caller ID Announcement (Always / Headset only)
        val shouldAnnounce = when (announcementMode) {
            CallerIdAnnouncementMode.ALWAYS -> true
            CallerIdAnnouncementMode.HEADSET_ONLY -> isHeadsetConnected()
            CallerIdAnnouncementMode.NEVER -> false
        }
        if (shouldAnnounce && callerName.isNotBlank()) {
            announceCallerId(callerName)
        }
    }

    private fun isHeadsetConnected(): Boolean {
        return runCatching {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    it.type == AudioDeviceInfo.TYPE_USB_HEADSET
            }
        }.getOrDefault(false)
    }

    private fun announceCallerId(callerName: String) {
        announceTts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                announceTts?.language = Locale.US
                announceTts?.setSpeechRate(0.95f)
                val params = Bundle().apply {
                    putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_RING)
                }
                announceTts?.speak(
                    "Incoming voice call from $callerName",
                    TextToSpeech.QUEUE_FLUSH,
                    params,
                    "caller_id_announce"
                )
            }
        }
    }

    fun stopRinging() {
        runCatching { ringtone?.stop() }
        ringtone = null
        runCatching { vibrator?.cancel() }
        runCatching {
            announceTts?.stop()
            announceTts?.shutdown()
        }
        announceTts = null
    }

    fun startOutgoingRingback() {
        stopOutgoingRingback()
        configureCallAudio(speakerOn = false)
        runCatching {
            ringbackTone = ToneGenerator(AudioManager.STREAM_VOICE_CALL, 55).apply {
                startTone(ToneGenerator.TONE_SUP_RINGTONE, 2600)
            }
        }
    }

    fun stopOutgoingRingback() {
        runCatching {
            ringbackTone?.stopTone()
            ringbackTone?.release()
        }
        ringbackTone = null
    }

    fun configureCallAudio(speakerOn: Boolean) {
        runCatching {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = speakerOn
        }
    }

    fun startVoicePlayback(
        customAudioUri: String?,
        preset: VoiceScriptPreset,
        speakerOn: Boolean
    ) {
        configureCallAudio(speakerOn)
        if (!customAudioUri.isNullOrBlank()) {
            val started = startCustomAudio(customAudioUri)
            if (started) return
        }
        startSimulatedTts(preset)
    }

    private fun startCustomAudio(uriString: String): Boolean {
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(context, Uri.parse(uriString))
                isLooping = false
                prepare()
                start()
            }
            mediaPlayer = player
            true
        }.getOrDefault(false)
    }

    private fun startSimulatedTts(preset: VoiceScriptPreset) {
        if (preset == VoiceScriptPreset.SILENT || preset.lines.isEmpty()) return
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.language = Locale.US
                tts?.setSpeechRate(0.96f)
                tts?.setPitch(0.95f)
                scheduleLines(preset.lines, 0)
            }
        }
    }

    private fun scheduleLines(lines: List<String>, index: Int) {
        if (!ttsReady || index >= lines.size) return
        val delayMs = if (index == 0) 1300L else 4800L
        val runnable = Runnable {
            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_VOICE_CALL)
            }
            tts?.speak(lines[index], TextToSpeech.QUEUE_FLUSH, params, "fake_line_$index")
            scheduleLines(lines, index + 1)
        }
        voiceRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    fun pauseVoice(paused: Boolean) {
        runCatching {
            if (paused) {
                if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
            } else {
                mediaPlayer?.start()
            }
        }
    }

    fun release() {
        stopRinging()
        stopOutgoingRingback()
        voiceRunnable?.let { mainHandler.removeCallbacks(it) }
        voiceRunnable = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
        runCatching {
            audioManager.mode = AudioManager.MODE_NORMAL
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = false
        }
    }
}
