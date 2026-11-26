package com.example.puppycare

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build

object SoundManager {
    enum class Sfx {
        EAT, DRINK, BARK, LEVEL_UP, BUY, COIN
    }

    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<Sfx, Int>()
    private var initialized = false

    private var bgmPlayer: MediaPlayer? = null
    private var legacyEffectPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pauseBgm()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> bgmPlayer?.setVolume(0.25f, 0.25f)
            AudioManager.AUDIOFOCUS_GAIN -> {
                bgmPlayer?.setVolume(0.75f, 0.75f)
            }
        }
    }

    fun init(context: Context) {
        if (initialized) return
        val appCtx = context.applicationContext
        audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
            .apply {
                soundIds[Sfx.EAT] = load(appCtx, R.raw.sfx_eat, 1)
                soundIds[Sfx.DRINK] = load(appCtx, R.raw.sfx_drink, 1)
                soundIds[Sfx.BARK] = load(appCtx, R.raw.sfx_bark, 1)
                soundIds[Sfx.LEVEL_UP] = load(appCtx, R.raw.sfx_levelup, 1)
                soundIds[Sfx.BUY] = load(appCtx, R.raw.sfx_buy, 1)
                soundIds[Sfx.COIN] = load(appCtx, R.raw.sfx_coin, 1)
            }
        initialized = true
    }

    fun playSfx(context: Context, sfx: Sfx) {
        if (!PetHelper.isSfxOn(context)) return
        init(context)
        val id = soundIds[sfx] ?: return
        soundPool?.play(id, 0.9f, 0.9f, 1, 0, 1.0f)
    }

    fun playRawEffect(context: Context, rawResId: Int) {
        if (!PetHelper.isSfxOn(context)) return
        try {
            legacyEffectPlayer?.release()
            legacyEffectPlayer = MediaPlayer.create(context.applicationContext, rawResId)
            legacyEffectPlayer?.setOnCompletionListener {
                it.release()
                if (legacyEffectPlayer === it) legacyEffectPlayer = null
            }
            legacyEffectPlayer?.start()
        } catch (_: Exception) {
        }
    }

    fun startBgm(context: Context) {
        if (!PetHelper.isBgmOn(context)) {
            pauseBgm()
            return
        }
        val appCtx = context.applicationContext
        audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        requestAudioFocus()
        if (bgmPlayer == null) {
            bgmPlayer = MediaPlayer.create(appCtx, R.raw.ost_4)?.apply {
                isLooping = true
                setVolume(0.7f, 0.7f)
            }
        }
        if (bgmPlayer?.isPlaying == false) {
            bgmPlayer?.start()
        }
    }

    fun pauseBgm() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun stopBgm() {
        try {
            bgmPlayer?.stop()
            bgmPlayer?.release()
        } catch (_: Exception) {
        }
        bgmPlayer = null
        abandonAudioFocus()
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
            focusRequest = req
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(focusChangeListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(focusChangeListener)
        }
    }
}
