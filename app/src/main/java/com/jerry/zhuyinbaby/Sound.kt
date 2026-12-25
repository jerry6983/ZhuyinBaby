package com.jerry.zhuyinbaby

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** 女聲、音效、背景音樂。說話時背景音樂會自動變小聲 */
class Sound(private val ctx: Context, private val store: Store) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val paused = MutableStateFlow(false)
    private var job: Job? = null
    private var mp: MediaPlayer? = null
    private var bgm: MediaPlayer? = null
    private var quiet = false

    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
    ).build()
    private val popId = pool.load(ctx, R.raw.sfx_pop, 1)
    private val starId = pool.load(ctx, R.raw.sfx_star, 1)
    private val munchId = pool.load(ctx, R.raw.sfx_munch, 1)

    fun pop() { pool.play(popId, 0.7f, 0.7f, 1, 0, 1f) }
    fun star() { pool.play(starId, 0.55f, 0.55f, 1, 0, 1f) }
    fun munch() { pool.play(munchId, 0.9f, 0.9f, 1, 0, 1f) }

    /** 依序播放音檔，"~300" 是停 0.3 秒。新的一句會蓋掉上一句，被蓋掉的 then 不會執行 */
    fun say(vararg clips: String, then: () -> Unit = {}) {
        job?.cancel()
        job = scope.launch {
            duck(true)
            try {
                for (c in clips) {
                    paused.first { !it }
                    if (c.startsWith("~")) delay(c.drop(1).toLong()) else play(c)
                }
            } finally {
                duck(false)
            }
            paused.first { !it }
            then()
        }
    }

    fun hush() { job?.cancel(); job = null }

    private suspend fun play(name: String): Unit = suspendCancellableCoroutine { cont ->
        val m = MediaPlayer()
        val end = {
            if (mp === m) mp = null
            runCatching { m.release() }
            if (cont.isActive) cont.resume(Unit)
        }
        try {
            ctx.assets.openFd("voice/$name.ogg").use { m.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            m.setOnCompletionListener { end() }
            m.setOnErrorListener { _, _, _ -> end(); true }
            m.prepare()
            mp = m
            m.start()
        } catch (_: Exception) {
            end()
        }
        cont.invokeOnCancellation {
            if (mp === m) mp = null
            runCatching { m.release() }
        }
    }

    private fun duck(on: Boolean) {
        val v = if (on) 0.05f else 0.16f
        runCatching { bgm?.setVolume(v, v) }
    }

    /** 依目前狀態決定背景音樂要不要播 */
    fun syncBgm(allowed: Boolean = !quiet) {
        quiet = !allowed
        val want = allowed && store.music && !paused.value
        if (want) {
            if (bgm == null) bgm = MediaPlayer.create(ctx, R.raw.bgm)?.apply { isLooping = true; setVolume(0.16f, 0.16f) }
            runCatching { bgm?.start() }
        } else {
            runCatching { if (bgm?.isPlaying == true) bgm?.pause() }
        }
    }

    fun pause() {
        paused.value = true
        runCatching { mp?.pause() }
        syncBgm()
    }

    fun resume() {
        paused.value = false
        runCatching { mp?.start() }
        syncBgm()
    }

    fun release() {
        scope.cancel()
        pool.release()
        runCatching { bgm?.release() }
        bgm = null
    }
}

val Zy.solo: String get() = "a%02d".format(java.util.Locale.ROOT, n)
val Zy.phrase: String get() = "b%02d".format(java.util.Locale.ROOT, n)
