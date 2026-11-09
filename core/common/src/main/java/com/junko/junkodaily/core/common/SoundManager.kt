package com.junko.junkodaily.core.common

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

interface SoundManager {
    fun playWriteSound()
    fun playEraserSound()
    fun playCheerSound()
    fun playTodoSound()
    fun release()
}

class RealSoundManager(context: Context) : SoundManager {
    private val soundPool: SoundPool
    private val writeSound: Int
    private val eraserSound: Int
    private val cheerSound: Int
    private val todoSound: Int

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1) // 最大同时播放数
            .setAudioAttributes(audioAttributes)
            .build()

        // 加载音效
        writeSound = soundPool.load(context, R.raw.write_sound, 1)
        eraserSound = soundPool.load(context, R.raw.eraser_sound, 1)
        cheerSound = soundPool.load(context, R.raw.cheer_sound, 1)
        todoSound = soundPool.load(context, R.raw.todo_sound, 1)
    }

    override fun playWriteSound() {
        // 参数：soundID, leftVolume, rightVolume, priority, loop, rate
        soundPool.play(writeSound, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    override fun playEraserSound() {
        // 参数：soundID, leftVolume, rightVolume, priority, loop, rate
        soundPool.play(eraserSound, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    override fun playCheerSound() {
        // 参数：soundID, leftVolume, rightVolume, priority, loop, rate
        soundPool.play(cheerSound, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    override fun playTodoSound() {
        soundPool.play(todoSound, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    override fun release() {
        soundPool.release()
    }
}

class NoOpSoundManager : SoundManager {
    override fun playWriteSound() {}
    override fun playEraserSound() {}
    override fun playCheerSound() {}
    override fun playTodoSound() {}
    override fun release() {}
}

@Composable
fun rememberSoundManager(): SoundManager {
    val context = LocalContext.current.applicationContext
    val isPreview = LocalInspectionMode.current
    val soundEnabledState = rememberUpdatedState(LocalSoundEffectsEnabled.current)
    val delegate = remember(context, isPreview) {
        if (isPreview) {
            NoOpSoundManager()
        } else {
            RealSoundManager(context)
        }
    }
    val soundManager = remember(delegate) {
        EnabledSoundManager(delegate) { soundEnabledState.value }
    }

    // 当 Composable 销毁时清理资源
    DisposableEffect(soundManager) {
        onDispose {
            soundManager.release()
        }
    }
    return soundManager
}

private class EnabledSoundManager(
    private val delegate: SoundManager,
    private val isEnabled: () -> Boolean,
) : SoundManager {
    override fun playWriteSound() {
        if (isEnabled()) delegate.playWriteSound()
    }

    override fun playEraserSound() {
        if (isEnabled()) delegate.playEraserSound()
    }

    override fun playCheerSound() {
        if (isEnabled()) delegate.playCheerSound()
    }

    override fun playTodoSound() {
        if (isEnabled()) delegate.playTodoSound()
    }

    override fun release() {
        delegate.release()
    }
}
