package com.example.service

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.math.log10
import kotlin.math.sqrt

data class MicReading(
    val normalizedLevel: Float,
    val decibels: Float,
)

/**
 * Real-time microphone RMS level meter backed by Android AudioRecord.
 * Must only be collected when RECORD_AUDIO runtime permission has been granted.
 */
object AudioLevelMonitor {
    private const val SAMPLE_RATE = 16000

    @SuppressLint("MissingPermission")
    fun observeMicLevel(): Flow<MicReading> = flow {
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) {
            emit(MicReading(0f, -60f))
            return@flow
        }

        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2,
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                emit(MicReading(0f, -60f))
                return@flow
            }

            val buffer = ShortArray(minBuf)
            recorder.startRecording()

            while (currentCoroutineContext().isActive) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sum = 0.0
                    for (i in 0 until read) {
                        val s = buffer[i].toDouble()
                        sum += s * s
                    }
                    val rms = sqrt(sum / read)
                    val db = if (rms > 1.0) (20.0 * log10(rms / 32767.0)).toFloat() else -60f
                    val normalized = ((db + 55f) / 55f).coerceIn(0f, 1f)
                    emit(MicReading(normalized, db.coerceIn(-60f, 0f)))
                }
                delay(65L)
            }
        } catch (_: SecurityException) {
            emit(MicReading(0f, -60f))
        } catch (_: IllegalStateException) {
            emit(MicReading(0f, -60f))
        } finally {
            try {
                if (recorder?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    recorder.stop()
                }
                recorder?.release()
            } catch (_: Exception) {
                // Safe cleanup
            }
        }
    }.flowOn(Dispatchers.IO)
}
