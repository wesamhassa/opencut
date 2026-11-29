package com.zaitxcode.opencut.core.media

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max

/**
 * Decodes an audio track to a compact peak envelope for timeline visualization.
 * The result is display data only; it never modifies the source audio.
 */
object AudioWaveform {
    fun read(path: String, bucketCount: Int = 240): List<Float> {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        try {
            val source = Uri.parse(path)
            if (source.scheme == "content" || source.scheme == "file") {
                extractor.setDataSource(source.path ?: path)
            } else {
                extractor.setDataSource(path)
            }
            var track = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val candidate = extractor.getTrackFormat(i)
                if (candidate.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                    track = i
                    format = candidate
                    break
                }
            }
            if (track < 0 || format == null) return emptyList()
            extractor.selectTrack(track)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return emptyList()
            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val peaks = FloatArray(bucketCount)
            val sampleRate = format.intOrDefault(MediaFormat.KEY_SAMPLE_RATE, 44_100).toLong()
            val channels = format.intOrDefault(MediaFormat.KEY_CHANNEL_COUNT, 1).toLong()
            val durationUs = format.longOrZero(MediaFormat.KEY_DURATION)
            val expectedSamples = if (durationUs > 0L) {
                (durationUs * sampleRate * channels / 1_000_000L).coerceAtLeast(1L)
            } else 0L
            var totalSamples = 0L
            var inputDone = false
            var outputDone = false
            val info = MediaCodec.BufferInfo()
            var idleLoops = 0
            while (!outputDone && idleLoops < 10_000) {
                var progressed = false
                if (!inputDone) {
                    val inputIndex = decoder.dequeueInputBuffer(10_000)
                    if (inputIndex >= 0) {
                        val input = decoder.getInputBuffer(inputIndex) ?: continue
                        val size = extractor.readSampleData(input, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                        progressed = true
                    }
                }

                val outputIndex = decoder.dequeueOutputBuffer(info, 10_000)
                if (outputIndex >= 0) {
                    val output = decoder.getOutputBuffer(outputIndex)
                    if (output != null && info.size > 0) {
                        output.position(info.offset)
                        output.limit(info.offset + info.size)
                        val pcm = output.slice().order(ByteOrder.LITTLE_ENDIAN)
                        while (pcm.remaining() >= 2) {
                            val sample = abs(pcm.short.toInt()) / 32768f
                            val bucket = if (expectedSamples > 0L) {
                                ((totalSamples * bucketCount) / expectedSamples).toInt()
                                    .coerceIn(0, bucketCount - 1)
                            } else {
                                ((totalSamples / 1024L) % bucketCount).toInt()
                            }
                            peaks[bucket] = max(peaks[bucket], sample)
                            totalSamples++
                        }
                    }
                    outputDone = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                    decoder.releaseOutputBuffer(outputIndex, false)
                    progressed = true
                }
                if (progressed) idleLoops = 0 else idleLoops++
            }
            val maximum = peaks.maxOrNull() ?: 0f
            return peaks.map { if (maximum > 0f) (it / maximum).coerceIn(0f, 1f) else 0f }
        } catch (_: Throwable) {
            return emptyList()
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun MediaFormat.longOrZero(key: String): Long =
        if (containsKey(key)) getLong(key) else 0L

    private fun MediaFormat.intOrDefault(key: String, fallback: Int): Int =
        if (containsKey(key)) getInteger(key) else fallback
}
