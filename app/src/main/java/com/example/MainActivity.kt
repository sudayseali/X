package com.example

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import com.example.data.Dua
import com.example.data.DuaData
import com.example.data.XisnulMuslimDatabase
import com.example.data.XisnulMuslimRepository
import com.example.ui.XisnulMuslimApp
import com.example.ui.theme.XisnulMuslimTheme
import com.example.viewmodel.DuaViewModel
import com.example.viewmodel.DuaViewModelFactory
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var activeTtsDua: Dua? = null
    private var activeTtsIsArabic: Boolean = true
    private var lastAppliedSpeed: Float = 1.0f
    private lateinit var viewModel: DuaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load bundled Hisnul Muslim chapters, duas, and 233 MP3 mappings before initializing UI
        DuaData.ensureLoaded(this)

        // Setup Local Database and Repositories
        val database = XisnulMuslimDatabase.getDatabase(this)
        val repository = XisnulMuslimRepository(database.favoriteDao(), database.counterDao())

        // Setup ViewModel
        viewModel = ViewModelProvider(
            this,
            DuaViewModelFactory(repository)
        )[DuaViewModel::class.java]

        // Handle notification deep links on launch
        handleIntent(intent)

        // Setup TextToSpeech (TTS) as fallback for Somali translations and duas without MP3 recordings
        tts = TextToSpeech(this, this)

        setContent {
            val selectedTheme by viewModel.selectedTheme.collectAsState()
            val speechRate by viewModel.speechRate.collectAsState()

            // Live-update MediaPlayer speed when user taps 0.75x / 1.00x / 1.25x while playing
            LaunchedEffect(speechRate) {
                applyPlaybackSpeed(speechRate)
            }

            XisnulMuslimTheme(themeName = selectedTheme) {
                XisnulMuslimApp(
                    viewModel = viewModel,
                    onPlayDua = { dua, isArabic ->
                        playDuaAudio(dua, isArabic, speechRate)
                    },
                    onStopSpeak = { stopAllAudio() }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    runOnUiThread {
                        viewModel.isAudioPlaying.value = true
                    }
                }

                override fun onDone(utteranceId: String?) {
                    runOnUiThread {
                        if (utteranceId == "XISNUL_MUSLIM_SPEECH") {
                            activeTtsDua = null
                            viewModel.isAudioPlaying.value = false
                            viewModel.currentlyPlayingDuaId.value = null
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        activeTtsDua = null
                        viewModel.isAudioPlaying.value = false
                        viewModel.currentlyPlayingDuaId.value = null
                    }
                }
            })
        } else {
            Toast.makeText(this, "Aaladda codka lama bilaabi karin.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playDuaAudio(dua: Dua, isArabic: Boolean, rate: Float) {
        val audioFile = dua.audioFile
        if (isArabic && !audioFile.isNullOrBlank()) {
            playAssetMp3(dua, audioFile, rate)
        } else {
            val textToSpeak = if (isArabic) dua.arabic else dua.somali
            speakWithTts(dua, textToSpeak, isArabic, rate)
        }
    }

    private fun playAssetMp3(dua: Dua, audioFile: String, rate: Float) {
        stopAllAudio()
        viewModel.currentlyPlayingDuaId.value = dua.id
        try {
            val afd = assets.openFd("audio/$audioFile")
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnPreparedListener { mp ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            mp.playbackParams = mp.playbackParams.setSpeed(rate)
                        }
                    }
                    mp.start()
                    viewModel.isAudioPlaying.value = true
                }
                setOnCompletionListener {
                    releaseMediaPlayer()
                    viewModel.isAudioPlaying.value = false
                    viewModel.currentlyPlayingDuaId.value = null
                }
                setOnErrorListener { _, _, _ ->
                    releaseMediaPlayer()
                    viewModel.isAudioPlaying.value = false
                    viewModel.currentlyPlayingDuaId.value = null
                    // Graceful fallback to TTS if MP3 fails for any reason
                    speakWithTts(dua, dua.arabic, true, rate)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            releaseMediaPlayer()
            viewModel.isAudioPlaying.value = false
            viewModel.currentlyPlayingDuaId.value = null
            speakWithTts(dua, dua.arabic, true, rate)
        }
    }

    private fun applyPlaybackSpeed(rate: Float) {
        if (rate == lastAppliedSpeed) return
        lastAppliedSpeed = rate
        val player = mediaPlayer
        if (player != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    if (player.isPlaying) {
                        player.playbackParams = player.playbackParams.setSpeed(rate)
                    }
                }
            }
            return
        }
        val ttsDua = activeTtsDua
        if (ttsDua != null && viewModel.isAudioPlaying.value && isTtsReady) {
            val text = if (activeTtsIsArabic) ttsDua.arabic else ttsDua.somali
            speakWithTts(ttsDua, text, activeTtsIsArabic, rate)
        }
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) {
                    mp.stop()
                }
            }
            runCatching { mp.release() }
        }
        mediaPlayer = null
    }

    private fun speakWithTts(dua: Dua, text: String, isArabic: Boolean, rate: Float) {
        releaseMediaPlayer()
        val ttsEngine = tts ?: return
        if (!isTtsReady) {
            Toast.makeText(this, "Aaladda codka wali ma diyaarsana.", Toast.LENGTH_SHORT).show()
            return
        }

        lastAppliedSpeed = rate
        ttsEngine.setSpeechRate(rate)

        val result = if (isArabic) {
            ttsEngine.setLanguage(Locale("ar"))
        } else {
            // For appended Hisnul Muslim entries (id >= 1000), translation is English
            val translationLocale = if (dua.id >= 1000) Locale.ENGLISH else Locale.getDefault()
            ttsEngine.setLanguage(translationLocale)
        }

        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            activeTtsDua = null
            viewModel.isAudioPlaying.value = false
            viewModel.currentlyPlayingDuaId.value = null
            Toast.makeText(
                this,
                "Luuqaddan laguma taageerayo talofoonkaaga.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val cleanText = text.replace("(ثلاثاً)", "")
                .replace("(ثَلَاثاً)", "")
                .replace("(ثلاثا)", "")
                .replace("(سَبْعَ مَرَّاتٍ)", "")
                .replace("(مِائَةَ مَرَّةٍ)", "")
                .replace("[مِئَةَ مَرَّةٍ]", "")
                .replace("...", "")

            activeTtsDua = dua
            activeTtsIsArabic = isArabic
            viewModel.currentlyPlayingDuaId.value = dua.id
            val speakResult = ttsEngine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "XISNUL_MUSLIM_SPEECH")
            if (speakResult == TextToSpeech.SUCCESS) {
                viewModel.isAudioPlaying.value = true
            }
        }
    }

    private fun stopAllAudio() {
        releaseMediaPlayer()
        activeTtsDua = null
        tts?.stop()
        viewModel.isAudioPlaying.value = false
        viewModel.currentlyPlayingDuaId.value = null
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            val targetDuaId = it.getIntExtra("target_dua_id", -1)
            if (targetDuaId != -1) {
                viewModel.currentDuaId.value = targetDuaId
            }
            val showFavorites = it.getBooleanExtra("show_favorites", false)
            if (showFavorites) {
                viewModel.favoritesOnly.value = true
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onDestroy() {
        releaseMediaPlayer()
        tts?.let {
            it.stop()
            it.shutdown()
        }
        super.onDestroy()
    }
}
