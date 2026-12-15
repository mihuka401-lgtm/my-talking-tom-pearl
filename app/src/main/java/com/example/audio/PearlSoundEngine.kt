package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PearlSoundEngine(context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var tts: TextToSpeech? = null
  private var ttsReady = false

  @Volatile
  var isMuted: Boolean = false

  private val isRecording = AtomicBoolean(false)
  private var recordJob: Job? = null
  private var playbackJob: Job? = null
  private var recordedSamples: ShortArray = ShortArray(0)

  private val recordSampleRate = 16000
  private val repeatSampleRate = 23600 // ~1.47x higher pitch & speed like Talking Tom

  init {
    try {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val ru = Locale("ru", "RU")
          val result = tts?.setLanguage(ru)
          if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale.getDefault())
          }
          tts?.setPitch(1.45f)
          tts?.setSpeechRate(1.08f)
          ttsReady = true
        }
      }
    } catch (_: Throwable) {
      ttsReady = false
    }
  }

  fun playPokeBoing() {
    playSynthesized(durationMs = 190) { t, _ ->
      val freq = 260.0 + 340.0 * sin(t * PI * 5.0) * (1.0 - t * 0.4)
      sin(2.0 * PI * freq * t) * (1.0 - t) * 0.45
    }
  }

  fun playPurrChime() {
    playSynthesized(durationMs = 240) { t, _ ->
      val f1 = 523.25
      val f2 = 659.25
      val env = (1.0 - t) * (1.0 - t)
      (sin(2.0 * PI * f1 * t) * 0.35 + sin(2.0 * PI * f2 * t) * 0.3) * env
    }
  }

  fun playChomp() {
    playSynthesized(durationMs = 220) { t, _ ->
      val burst1 = if (t < 0.42) sin(2.0 * PI * (180.0 + 220.0 * t) * t) * (1.0 - t * 2.1) else 0.0
      val burst2 = if (t > 0.48) sin(2.0 * PI * (240.0 + 280.0 * (t - 0.48)) * t) * (1.0 - (t - 0.48) * 1.8) else 0.0
      (burst1 + burst2) * 0.55
    }
  }

  fun playBubblePop() {
    playSynthesized(durationMs = 90) { t, _ ->
      val freq = 420.0 + 780.0 * t
      sin(2.0 * PI * freq * t) * (1.0 - t) * 0.35
    }
  }

  fun playWaterSplash() {
    playSynthesized(durationMs = 260) { t, idx ->
      val pseudoNoise = (((idx * 1103515245 + 12345) ushr 16) and 0x7FFF) / 32768.0 * 2.0 - 1.0
      val shimmer = sin(2.0 * PI * (480.0 + 200.0 * sin(t * 14.0)) * t)
      (pseudoNoise * 0.28 + shimmer * 0.14) * (1.0 - t * 0.85)
    }
  }

  fun playLampToggle(turningOff: Boolean) {
    playSynthesized(durationMs = 300) { t, _ ->
      val freq = if (turningOff) 520.0 - 220.0 * t else 360.0 + 300.0 * t
      sin(2.0 * PI * freq * t) * (1.0 - t) * 0.38
    }
  }

  fun playCoinCatch() {
    playSynthesized(durationMs = 150) { t, _ ->
      val freq = if (t < 0.45) 880.0 else 1174.66
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.7) * 0.4
    }
  }

  fun playLevelUp() {
    playSynthesized(durationMs = 460) { t, _ ->
      val freq = when {
        t < 0.25 -> 523.25
        t < 0.50 -> 659.25
        t < 0.75 -> 783.99
        else -> 1046.50
      }
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.5) * 0.4
    }
  }

  fun playBlenderMix() {
    playSynthesized(durationMs = 680) { t, idx ->
      val motorFreq = 130.0 + 180.0 * sin(t * PI)
      val whir = sin(2.0 * PI * motorFreq * t) * 0.35 + sin(2.0 * PI * (motorFreq * 2.1) * t) * 0.2
      val fizz = ((((idx * 1103515245 + 12345) ushr 16) and 0x7FFF) / 32768.0 * 2.0 - 1.0) * 0.14
      (whir + fizz) * sin(t * PI)
    }
  }

  fun playSlurpSip() {
    playSynthesized(durationMs = 340) { t, _ ->
      val freq = 310.0 + 480.0 * t + 60.0 * sin(t * 45.0)
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.3) * 0.45
    }
  }

  fun playSparkleChime() {
    playSynthesized(durationMs = 380) { t, _ ->
      val freq = when {
        t < 0.33 -> 783.99
        t < 0.66 -> 987.77
        else -> 1318.51
      }
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.4) * 0.4
    }
  }

  fun playFunnyCough() {
    playSynthesized(durationMs = 280) { t, _ ->
      val env = if (t < 0.4) (1.0 - t * 2.0) else if (t > 0.55) (1.0 - (t - 0.55) * 2.0) else 0.0
      sin(2.0 * PI * (145.0 - 40.0 * t) * t) * env.coerceAtLeast(0.0) * 0.5
    }
  }

  fun playGiftOpen() {
    playSynthesized(durationMs = 420) { t, _ ->
      val freq = when {
        t < 0.25 -> 587.33
        t < 0.50 -> 739.99
        t < 0.75 -> 880.00
        else -> 1174.66
      }
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.35) * 0.42
    }
  }

  fun playBombBuzz() {
    playSynthesized(durationMs = 240) { t, _ ->
      val freq = 140.0 - 65.0 * t
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.5) * 0.48
    }
  }

  fun playEquipSound() {
    playSynthesized(durationMs = 170) { t, _ ->
      val freq = 660.0 + 320.0 * t
      sin(2.0 * PI * freq * t) * (1.0 - t * 0.6) * 0.38
    }
  }

  fun speakFunnyPhrase(
    phrase: String,
    onStart: () -> Unit,
    onDone: () -> Unit,
  ) {
    if (isMuted) {
      onStart()
      scope.launch {
        delay(800L)
        onDone()
      }
      return
    }
    if (!ttsReady || tts == null) {
      // Fallback animated chatter tone if TTS unavailable
      onStart()
      scope.launch {
        playChatterFallback()
        onDone()
      }
      return
    }
    val utteranceId = "pearl_${System.currentTimeMillis()}"
    tts?.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(id: String?) {
          onStart()
        }

        override fun onDone(id: String?) {
          onDone()
        }

        @Deprecated("Deprecated in Java")
        override fun onError(id: String?) {
          onDone()
        }
      }
    )
    tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
  }

  private suspend fun playChatterFallback() {
    playSynthesizedBlocking(durationMs = 650) { t, _ ->
      val freq = 380.0 + 180.0 * sin(t * 28.0)
      sin(2.0 * PI * freq * t) * sin(t * PI) * 0.3
    }
  }

  @SuppressLint("MissingPermission")
  fun startRecording(
    onAmplitude: (Float) -> Unit,
    onMaxDurationReached: () -> Unit,
  ) {
    if (isRecording.get()) return
    playbackJob?.cancel()
    isRecording.set(true)

    recordJob = scope.launch {
      val minBuf = AudioRecord.getMinBufferSize(
        recordSampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(2048)

      var recorder: AudioRecord? = null
      val captured = ArrayList<Short>(recordSampleRate * 5)
      try {
        recorder = AudioRecord(
          MediaRecorder.AudioSource.MIC,
          recordSampleRate,
          AudioFormat.CHANNEL_IN_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
          minBuf * 2,
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
          isRecording.set(false)
          onAmplitude(0f)
          return@launch
        }
        recorder.startRecording()
        val buffer = ShortArray(minBuf / 2)
        val maxSamples = recordSampleRate * 5 // 5 seconds max

        while (isActive && isRecording.get() && captured.size < maxSamples) {
          val read = recorder.read(buffer, 0, buffer.size)
          if (read > 0) {
            var peak = 0
            for (i in 0 until read) {
              val s = buffer[i]
              captured.add(s)
              val a = abs(s.toInt())
              if (a > peak) peak = a
            }
            val norm = (peak / 14000f).coerceIn(0f, 1f)
            onAmplitude(norm)
          }
        }
        recordedSamples = captured.toShortArray()
        if (captured.size >= maxSamples && isRecording.get()) {
          isRecording.set(false)
          onMaxDurationReached()
        }
      } catch (_: Throwable) {
        recordedSamples = ShortArray(0)
        isRecording.set(false)
      } finally {
        try {
          recorder?.stop()
        } catch (_: Throwable) {
        }
        try {
          recorder?.release()
        } catch (_: Throwable) {
        }
        onAmplitude(0f)
      }
    }
  }

  fun stopRecordingAndRepeat(
    onStartRepeat: () -> Unit,
    onAmplitude: (Float) -> Unit,
    onFinished: () -> Unit,
  ) {
    isRecording.set(false)
    playbackJob?.cancel()
    playbackJob = scope.launch {
      recordJob?.join()
      val samples = recordedSamples
      if (samples.size < 1600) {
        onFinished()
        return@launch
      }

      // Boost recorded volume gently for clarity
      val amplified = ShortArray(samples.size) { i ->
        (samples[i] * 1.45f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }

      onStartRepeat()
      var track: AudioTrack? = null
      try {
        val minBuf = AudioTrack.getMinBufferSize(
          repeatSampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(2048)

        track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(repeatSampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(minBuf * 2)
          .setTransferMode(AudioTrack.MODE_STREAM)
          .build()

        track.play()
        val chunkSize = 1024
        var offset = 0
        while (isActive && offset < amplified.size) {
          val count = minOf(chunkSize, amplified.size - offset)
          var peak = 0
          for (i in offset until offset + count) {
            val a = abs(amplified[i].toInt())
            if (a > peak) peak = a
          }
          onAmplitude((peak / 16000f).coerceIn(0.1f, 1f))
          track.write(amplified, offset, count)
          offset += count
        }
        delay(180)
      } catch (_: Throwable) {
      } finally {
        try {
          track?.stop()
        } catch (_: Throwable) {
        }
        try {
          track?.release()
        } catch (_: Throwable) {
        }
        onAmplitude(0f)
        onFinished()
      }
    }
  }

  private fun playSynthesized(
    durationMs: Int,
    wave: (tNorm: Double, sampleIndex: Int) -> Double,
  ) {
    if (isMuted) return
    scope.launch { playSynthesizedBlocking(durationMs, wave) }
  }

  private fun playSynthesizedBlocking(
    durationMs: Int,
    wave: (tNorm: Double, sampleIndex: Int) -> Double,
  ) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(256)
    val pcm = ShortArray(numSamples)
    for (i in 0 until numSamples) {
      val t = i.toDouble() / numSamples
      val sample = wave(t, i).coerceIn(-1.0, 1.0)
      pcm[i] = (sample * Short.MAX_VALUE * 0.7).toInt().toShort()
    }

    var track: AudioTrack? = null
    try {
      track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        )
        .setBufferSizeInBytes(pcm.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(pcm, 0, pcm.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 40L)
    } catch (_: Throwable) {
    } finally {
      try {
        track?.release()
      } catch (_: Throwable) {
      }
    }
  }

  fun release() {
    isRecording.set(false)
    recordJob?.cancel()
    playbackJob?.cancel()
    try {
      tts?.stop()
      tts?.shutdown()
    } catch (_: Throwable) {
    }
    scope.cancel()
  }
}
