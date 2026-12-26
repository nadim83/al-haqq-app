package com.example.ui.components.cartoon

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.exp

private const val TAG = "CartoonAudioPlayer"

private data class ParsedWavPcm(
    val sampleRate: Int,
    val channels: Int,
    val bitsPerSample: Int,
    val dataOffset: Int,
    val dataSize: Int
)

/**
 * Reliable audio player for neural AI cartoon voice files.
 *
 * Uses direct [AudioTrack] streaming for uncompressed PCM16 WAV files (eliminates MediaPlayer
 * emulator codec errors and pre-start PlaybackParams crashes) and falls back to [MediaPlayer]
 * with FileDescriptor for MP3/OGG or compressed formats.
 */
class CartoonAudioPlayer(
    private val onPlaybackCompleted: (Int) -> Unit,
    private val onPlaybackError: (Int, String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null
    private var pcmThread: Thread? = null
    private var pcmStopFlag = AtomicBoolean(false)

    @Volatile
    private var activeToken = 0

    @Volatile
    private var prepared = false

    @Volatile
    private var isDisposed = false

    @Volatile
    private var currentSpeed = 1.0f

    @Volatile
    private var trackDurationMs = 0

    @Volatile
    private var trackPositionMs = 0

    @Volatile
    private var isTrackPlaying = false

    private var currentFilePath: String? = null

    fun playFile(
        file: File,
        speedMultiplier: Float,
        seekPositionMs: Int = 0
    ): Int {
        if (isDisposed) return activeToken
        stopActivePlayback()
        activeToken += 1
        val token = activeToken
        currentFilePath = file.absolutePath
        currentSpeed = speedMultiplier.coerceIn(0.75f, 1.35f)
        trackDurationMs = 0
        trackPositionMs = seekPositionMs.coerceAtLeast(0)

        if (!file.exists() || file.length() <= 44L) {
            postError(token, "অডিও ফাইল পাওয়া যায়নি বা খালি")
            return token
        }

        val wavInfo = runCatching { parsePcm16WavHeader(file) }.getOrNull()
        if (wavInfo != null && wavInfo.bitsPerSample == 16 && (wavInfo.channels == 1 || wavInfo.channels == 2)) {
            playWavWithAudioTrack(file, wavInfo, token, currentSpeed, seekPositionMs)
        } else {
            playWithMediaPlayer(file, token, currentSpeed, seekPositionMs)
        }
        return token
    }

    private fun playWavWithAudioTrack(
        file: File,
        wav: ParsedWavPcm,
        token: Int,
        initialSpeed: Float,
        seekPositionMs: Int
    ) {
        val bytesPerSample = wav.bitsPerSample / 8
        val frameSize = wav.channels * bytesPerSample
        val byteRate = wav.sampleRate * frameSize
        if (byteRate <= 0 || wav.dataSize <= 0) {
            playWithMediaPlayer(file, token, initialSpeed, seekPositionMs)
            return
        }

        trackDurationMs = ((wav.dataSize.toLong() * 1000L) / byteRate.toLong()).toInt().coerceAtLeast(1)
        val stopFlag = AtomicBoolean(false)
        pcmStopFlag = stopFlag

        val channelMask = if (wav.channels == 2) {
            AudioFormat.CHANNEL_OUT_STEREO
        } else {
            AudioFormat.CHANNEL_OUT_MONO
        }
        val minBuf = AudioTrack.getMinBufferSize(
            wav.sampleRate,
            channelMask,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)
        val bufferSize = maxOf(minBuf, frameSize * 2048)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(wav.sampleRate)
                        .setChannelMask(channelMask)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack creation failed, trying MediaPlayer fallback", e)
            playWithMediaPlayer(file, token, initialSpeed, seekPositionMs)
            return
        }

        audioTrack = track
        prepared = true
        isTrackPlaying = true

        val thread = Thread({
            var completedNaturally = false
            try {
                val safeSeekBytes = ((seekPositionMs.toLong() * byteRate.toLong()) / 1000L)
                    .coerceIn(0L, (wav.dataSize - frameSize).coerceAtLeast(0).toLong())
                val alignedSeekBytes = (safeSeekBytes / frameSize) * frameSize

                val studioGain = computeStudioVoiceGain(file, wav)
                val hpCoeff = exp((-2.0 * Math.PI * 60.0) / wav.sampleRate.toDouble()).toFloat().coerceIn(0.94f, 0.994f)
                val presenceMix = (0.025f * (24000f / wav.sampleRate.toFloat())).coerceIn(0.01f, 0.035f)
                val prevX = FloatArray(wav.channels)
                val prevHp = FloatArray(wav.channels)
                val prevShelfX = FloatArray(wav.channels)
                val totalFrames = (wav.dataSize / frameSize).toLong()
                val fadeInFrames = (wav.sampleRate * 0.005f).toLong().coerceAtLeast(1L)
                val fadeOutFrames = (wav.sampleRate * 0.008f).toLong().coerceAtLeast(1L)

                track.play()
                applyAudioTrackSpeedSafe(track, currentSpeed)

                val chunk = ByteArray(4096.coerceAtMost(bufferSize).let { it - (it % frameSize) }.coerceAtLeast(frameSize))
                var bytesWrittenTotal = alignedSeekBytes

                FileInputStream(file).use { fis ->
                    var toSkip = wav.dataOffset.toLong() + alignedSeekBytes
                    while (toSkip > 0L && !stopFlag.get() && !isDisposed && token == activeToken) {
                        val skipped = fis.skip(toSkip)
                        if (skipped <= 0L) {
                            if (fis.read() == -1) break
                            toSkip -= 1L
                        } else {
                            toSkip -= skipped
                        }
                    }

                    var remaining = wav.dataSize.toLong() - alignedSeekBytes
                    while (remaining > 0L && !stopFlag.get() && !isDisposed && token == activeToken) {
                        val maxRead = minOf(chunk.size.toLong(), remaining).toInt()
                        val read = fis.read(chunk, 0, maxRead)
                        if (read <= 0) break
                        val alignedRead = read - (read % frameSize)
                        if (alignedRead <= 0) break

                        val startFrameIndex = bytesWrittenTotal / frameSize
                        processStudioVocalPcm16(
                            buffer = chunk,
                            byteCount = alignedRead,
                            channels = wav.channels,
                            gain = studioGain,
                            hpCoeff = hpCoeff,
                            presenceMix = presenceMix,
                            prevX = prevX,
                            prevHp = prevHp,
                            prevShelfX = prevShelfX,
                            startFrameIndex = startFrameIndex,
                            totalFrames = totalFrames,
                            fadeInFrames = fadeInFrames,
                            fadeOutFrames = fadeOutFrames
                        )

                        var offset = 0
                        while (offset < alignedRead && !stopFlag.get() && !isDisposed && token == activeToken) {
                            val written = track.write(chunk, offset, alignedRead - offset)
                            if (written < 0) {
                                throw IllegalStateException("AudioTrack write failed ($written)")
                            }
                            if (written == 0) break
                            offset += written
                        }
                        bytesWrittenTotal += alignedRead
                        remaining -= alignedRead
                        trackPositionMs = ((bytesWrittenTotal * 1000L) / byteRate.toLong())
                            .toInt()
                            .coerceIn(0, trackDurationMs)
                    }
                }

                if (!stopFlag.get() && !isDisposed && token == activeToken) {
                    // Wait briefly for buffered tail samples to finish playing
                    val expectedFrames = (bytesWrittenTotal / frameSize).toInt()
                    val drainDeadlineMs = System.currentTimeMillis() + 1100L
                    while (!stopFlag.get() && !isDisposed && token == activeToken && System.currentTimeMillis() < drainDeadlineMs) {
                        val headPos = runCatching { track.playbackHeadPosition }.getOrDefault(expectedFrames)
                        val playedFrames = (alignedSeekBytes / frameSize).toInt() + headPos
                        if (playedFrames >= expectedFrames - (wav.sampleRate / 20)) break
                        Thread.sleep(25L)
                    }
                    completedNaturally = true
                }
            } catch (e: Exception) {
                if (!stopFlag.get() && !isDisposed && token == activeToken) {
                    Log.e(TAG, "AudioTrack playback error", e)
                    mainHandler.post {
                        if (!isDisposed && token == activeToken) {
                            playWithMediaPlayer(file, token, currentSpeed, seekPositionMs)
                        }
                    }
                    return@Thread
                }
            } finally {
                if (token == activeToken) {
                    isTrackPlaying = false
                }
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                }
                runCatching { track.release() }
                if (audioTrack === track) {
                    audioTrack = null
                }
            }

            if (completedNaturally && !stopFlag.get() && !isDisposed && token == activeToken) {
                trackPositionMs = trackDurationMs
                mainHandler.post {
                    if (!isDisposed && token == activeToken) {
                        onPlaybackCompleted(token)
                    }
                }
            }
        }, "cartoon_pcm_player_$token").apply {
            isDaemon = true
        }
        pcmThread = thread
        thread.start()
    }

    private fun playWithMediaPlayer(
        file: File,
        token: Int,
        speed: Float,
        seekPositionMs: Int
    ) {
        if (isDisposed || token != activeToken) return
        stopMediaPlayerOnly()
        prepared = false

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                FileInputStream(file).use { fis ->
                    setDataSource(fis.fd)
                }
                setOnPreparedListener { mp ->
                    if (isDisposed || token != activeToken) {
                        runCatching { mp.release() }
                        return@setOnPreparedListener
                    }
                    prepared = true
                    if (seekPositionMs > 0 && seekPositionMs < mp.duration - 250) {
                        runCatching { mp.seekTo(seekPositionMs) }
                    }
                    runCatching {
                        mp.start()
                        // Apply PlaybackParams only AFTER start() and only when non-default speed is requested.
                        if (abs(speed - 1.0f) > 0.02f) {
                            applyMediaPlayerSpeedSafe(mp, speed)
                        }
                    }.onFailure { err ->
                        Log.e(TAG, "MediaPlayer start failed", err)
                        postError(token, "অডিও চালু করা যায়নি: ${err.localizedMessage.orEmpty()}")
                    }
                }
                setOnCompletionListener {
                    mainHandler.post {
                        if (!isDisposed && token == activeToken) {
                            onPlaybackCompleted(token)
                        }
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                    postError(token, "অডিও প্লেব্যাক সমস্যা (code=$what/$extra)")
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer", e)
            postError(token, e.localizedMessage ?: "অডিও চালু হয়নি")
        }
    }

    private fun computeStudioVoiceGain(file: File, wav: ParsedWavPcm): Float {
        return runCatching {
            val scanBuf = ByteArray(8192)
            var peak = 0
            var activeSum = 0.0
            var activeCount = 0L
            FileInputStream(file).use { fis ->
                var toSkip = wav.dataOffset.toLong()
                while (toSkip > 0L) {
                    val skipped = fis.skip(toSkip)
                    if (skipped <= 0L) break
                    toSkip -= skipped
                }
                var remaining = wav.dataSize.toLong()
                while (remaining > 0L) {
                    val read = fis.read(scanBuf, 0, minOf(scanBuf.size.toLong(), remaining).toInt())
                    if (read <= 0) break
                    val evenEnd = read - (read % 2)
                    var i = 0
                    while (i < evenEnd) {
                        val lo = scanBuf[i].toInt() and 0xFF
                        val hi = scanBuf[i + 1].toInt() shl 8
                        val sample = abs(hi or lo)
                        if (sample > peak) peak = sample
                        if (sample > 450) {
                            activeSum += sample.toDouble()
                            activeCount += 1L
                        }
                        i += 4
                    }
                    remaining -= read
                }
            }
            if (peak <= 700 || activeCount == 0L) {
                1.0f
            } else {
                val avgActive = (activeSum / activeCount.toDouble()).toFloat()
                // Gentle, transparent vocal leveling without over-boosting noise or breaths
                val rmsTargetGain = 5400f / avgActive.coerceAtLeast(1300f)
                val safeCeilingGain = 29000f / peak.toFloat()
                minOf(maxOf(safeCeilingGain, rmsTargetGain), 1.45f).coerceAtLeast(1.0f)
            }
        }.getOrDefault(1.0f)
    }

    private fun processStudioVocalPcm16(
        buffer: ByteArray,
        byteCount: Int,
        channels: Int,
        gain: Float,
        hpCoeff: Float,
        presenceMix: Float,
        prevX: FloatArray,
        prevHp: FloatArray,
        prevShelfX: FloatArray,
        startFrameIndex: Long,
        totalFrames: Long,
        fadeInFrames: Long,
        fadeOutFrames: Long
    ) {
        val frameBytes = channels * 2
        var offset = 0
        var frameIdx = startFrameIndex
        while (offset + frameBytes <= byteCount) {
            val fadeGain = when {
                frameIdx < fadeInFrames -> (frameIdx.toFloat() / fadeInFrames.toFloat()).coerceIn(0f, 1f)
                totalFrames > fadeOutFrames && frameIdx > (totalFrames - fadeOutFrames) ->
                    ((totalFrames - frameIdx).toFloat() / fadeOutFrames.toFloat()).coerceIn(0f, 1f)
                else -> 1.0f
            }

            for (ch in 0 until channels) {
                val idx = offset + ch * 2
                val lo = buffer[idx].toInt() and 0xFF
                val hi = buffer[idx + 1].toInt() shl 8
                val raw = (hi or lo).toFloat()

                // 1. Sub-60Hz rumble & DC removal filter (preserves natural vocal chest warmth)
                val hp = hpCoeff * (prevHp[ch] + raw - prevX[ch])
                prevX[ch] = raw
                prevHp[ch] = hp

                // 2. Subtle consonant air without sibilance or metallic hiss
                val highDelta = hp - prevShelfX[ch]
                prevShelfX[ch] = hp
                val crisp = hp + presenceMix * highDelta

                // 3. Natural loudness leveling + clean soft-knee ceiling limiter
                var norm = (crisp * gain * fadeGain) / 32768f
                val absNorm = abs(norm)
                if (absNorm > 0.90f) {
                    val sign = if (norm >= 0f) 1f else -1f
                    val excess = absNorm - 0.90f
                    norm = sign * (0.90f + (0.09f * excess) / (0.09f + excess))
                }

                val outSample = (norm * 32767f).toInt().coerceIn(-32767, 32767)
                buffer[idx] = (outSample and 0xFF).toByte()
                buffer[idx + 1] = ((outSample shr 8) and 0xFF).toByte()
            }
            offset += frameBytes
            frameIdx += 1L
        }
    }

    private fun parsePcm16WavHeader(file: File): ParsedWavPcm? {
        val headerBuf = ByteArray(minOf(file.length(), 4096L).toInt())
        if (headerBuf.size < 44) return null
        FileInputStream(file).use { fis ->
            var readTotal = 0
            while (readTotal < headerBuf.size) {
                val r = fis.read(headerBuf, readTotal, headerBuf.size - readTotal)
                if (r <= 0) break
                readTotal += r
            }
            if (readTotal < 44) return null
        }

        val bb = ByteBuffer.wrap(headerBuf).order(ByteOrder.LITTLE_ENDIAN)
        if (String(headerBuf, 0, 4, Charsets.US_ASCII) != "RIFF") return null
        if (String(headerBuf, 8, 4, Charsets.US_ASCII) != "WAVE") return null

        var offset = 12
        var audioFormat = -1
        var channels = -1
        var sampleRate = -1
        var bitsPerSample = -1
        var dataOffset = -1
        var dataSize = -1

        while (offset + 8 <= headerBuf.size) {
            val chunkId = String(headerBuf, offset, 4, Charsets.US_ASCII)
            val chunkSize = bb.getInt(offset + 4)
            if (chunkSize < 0) break
            val payloadStart = offset + 8
            when (chunkId) {
                "fmt " -> {
                    if (payloadStart + 16 <= headerBuf.size) {
                        audioFormat = bb.getShort(payloadStart).toInt() and 0xFFFF
                        channels = bb.getShort(payloadStart + 2).toInt() and 0xFFFF
                        sampleRate = bb.getInt(payloadStart + 4)
                        bitsPerSample = bb.getShort(payloadStart + 14).toInt() and 0xFFFF
                    }
                }
                "data" -> {
                    dataOffset = payloadStart
                    val remainingInFile = (file.length() - payloadStart.toLong()).coerceAtLeast(0L).toInt()
                    dataSize = if (chunkSize == 0 || chunkSize > remainingInFile) remainingInFile else chunkSize
                    break
                }
            }
            val paddedSize = chunkSize + (chunkSize and 1)
            val next = payloadStart + paddedSize
            if (next <= offset) break
            offset = next
        }

        if (audioFormat != 1 || channels !in 1..2 || sampleRate !in 8000..48000 || bitsPerSample != 16 || dataOffset < 0 || dataSize <= 0) {
            return null
        }
        return ParsedWavPcm(
            sampleRate = sampleRate,
            channels = channels,
            bitsPerSample = bitsPerSample,
            dataOffset = dataOffset,
            dataSize = dataSize
        )
    }

    fun applySpeed(speedMultiplier: Float) {
        currentSpeed = speedMultiplier.coerceIn(0.75f, 1.35f)
        audioTrack?.let { track ->
            if (isTrackPlaying) {
                applyAudioTrackSpeedSafe(track, currentSpeed)
            }
        }
        val mp = mediaPlayer ?: return
        if (prepared && runCatching { mp.isPlaying }.getOrDefault(false)) {
            applyMediaPlayerSpeedSafe(mp, currentSpeed)
        }
    }

    private fun applyAudioTrackSpeedSafe(track: AudioTrack, speed: Float) {
        if (abs(speed - 1.0f) <= 0.02f) {
            runCatching {
                val params = PlaybackParams().setSpeed(1.0f).setPitch(1.0f)
                track.playbackParams = params
            }
            return
        }
        runCatching {
            val params = PlaybackParams()
                .setSpeed(speed.coerceIn(0.75f, 1.35f))
                .setPitch(1.0f)
            track.playbackParams = params
        }.onFailure { err ->
            Log.w(TAG, "AudioTrack speed adjustment skipped", err)
        }
    }

    private fun applyMediaPlayerSpeedSafe(mp: MediaPlayer, speed: Float) {
        runCatching {
            val params = PlaybackParams()
                .setSpeed(speed.coerceIn(0.75f, 1.35f))
                .setPitch(1.0f)
            mp.playbackParams = params
        }.onFailure { err ->
            Log.w(TAG, "MediaPlayer speed adjustment skipped", err)
        }
    }

    fun currentPositionMs(): Int {
        if (audioTrack != null || isTrackPlaying || trackDurationMs > 0) {
            return trackPositionMs.coerceAtLeast(0)
        }
        val mp = mediaPlayer ?: return 0
        if (!prepared) return 0
        return runCatching { mp.currentPosition }.getOrDefault(0).coerceAtLeast(0)
    }

    fun durationMs(): Int {
        if (trackDurationMs > 0) {
            return trackDurationMs
        }
        val mp = mediaPlayer ?: return 0
        if (!prepared) return 0
        return runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
    }

    fun isSameFile(file: File): Boolean = currentFilePath == file.absolutePath

    fun stop() {
        activeToken += 1
        stopActivePlayback()
    }

    private fun stopActivePlayback() {
        prepared = false
        currentFilePath = null
        isTrackPlaying = false
        pcmStopFlag.set(true)
        val oldThread = pcmThread
        pcmThread = null
        val oldTrack = audioTrack
        audioTrack = null
        if (oldTrack != null) {
            runCatching { oldTrack.pause() }
            runCatching { oldTrack.flush() }
            runCatching { oldTrack.stop() }
        }
        if (oldThread != null && oldThread !== Thread.currentThread()) {
            oldThread.interrupt()
        }
        stopMediaPlayerOnly()
        trackDurationMs = 0
        trackPositionMs = 0
    }

    private fun stopMediaPlayerOnly() {
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                old.setOnPreparedListener(null)
                old.setOnCompletionListener(null)
                old.setOnErrorListener(null)
                if (old.isPlaying) old.stop()
            }
            runCatching { old.release() }
        }
    }

    private fun postError(token: Int, message: String) {
        mainHandler.post {
            if (!isDisposed && token == activeToken) {
                onPlaybackError(token, message)
            }
        }
    }

    fun release() {
        isDisposed = true
        mainHandler.removeCallbacksAndMessages(null)
        stop()
    }
}
