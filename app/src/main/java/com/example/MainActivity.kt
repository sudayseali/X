package com.example

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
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

class MainActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var lastAppliedSpeed: Float = 1.0f
    private lateinit var viewModel: DuaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load bundled Hisnul Muslim chapters, duas, and verified MP3 mappings before initializing UI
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
                    onPlayDua = { dua ->
                        playDuaAudio(dua, speechRate)
                    },
                    onStopAudio = { stopAllAudio() }
                )
            }
        }
    }

    private fun playDuaAudio(dua: Dua, rate: Float) {
        val audioFile = dua.audioFile
        if (audioFile.isNullOrBlank()) {
            stopAllAudio()
            return
        }
        playAssetMp3(dua, audioFile, rate)
    }

    private fun playAssetMp3(dua: Dua, audioFile: String, rate: Float) {
        stopAllAudio()
        lastAppliedSpeed = rate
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
                    Toast.makeText(
                        this@MainActivity,
                        "Codkan MP3 lama shidi karin.",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            releaseMediaPlayer()
            viewModel.isAudioPlaying.value = false
            viewModel.currentlyPlayingDuaId.value = null
            Toast.makeText(this, "Codkan MP3 lama helin.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyPlaybackSpeed(rate: Float) {
        if (rate == lastAppliedSpeed) return
        lastAppliedSpeed = rate
        val player = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                if (player.isPlaying) {
                    player.playbackParams = player.playbackParams.setSpeed(rate)
                }
            }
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

    private fun stopAllAudio() {
        releaseMediaPlayer()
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
        super.onDestroy()
    }
}
