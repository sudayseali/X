package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Dua
import com.example.data.DuaData
import com.example.data.XisnulMuslimRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DuaViewModel(private val repository: XisnulMuslimRepository) : ViewModel() {

    // Filter states
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val favoritesOnly = MutableStateFlow(false)
    val audioOnly = MutableStateFlow(false)

    // Font size settings (customization)
    val arabicFontSize = MutableStateFlow(24f) // sp
    val somaliFontSize = MutableStateFlow(16f) // sp

    // Audio recitation states
    val isAudioPlaying = MutableStateFlow(false)
    val currentlyPlayingDuaId = MutableStateFlow<Int?>(null)
    val speechRate = MutableStateFlow(1.0f)

    // Selected theme (Emerald, DeepOcean, WarmSand, DarkSlate)
    val selectedTheme = MutableStateFlow("Emerald")

    // Reminder states
    val reminderEnabled = MutableStateFlow(false)
    val reminderHour = MutableStateFlow(8)
    val reminderMinute = MutableStateFlow(30)
    val reminderDuaId = MutableStateFlow(-1)

    fun loadReminders(context: Context) {
        val prefs = context.getSharedPreferences("xisnul_reminder_prefs", Context.MODE_PRIVATE)
        reminderEnabled.value = prefs.getBoolean("reminder_enabled", false)
        reminderHour.value = prefs.getInt("reminder_hour", 8)
        reminderMinute.value = prefs.getInt("reminder_minute", 30)
        reminderDuaId.value = prefs.getInt("reminder_dua_id", -1)
    }

    fun updateReminder(context: Context, enabled: Boolean, hour: Int, minute: Int, duaId: Int) {
        reminderEnabled.value = enabled
        reminderHour.value = hour
        reminderMinute.value = minute
        reminderDuaId.value = duaId

        if (enabled) {
            com.example.receiver.ReminderManager.scheduleReminder(context, hour, minute, duaId)
        } else {
            com.example.receiver.ReminderManager.cancelReminder(context)
        }
    }

    // Reactive favorites set for quick O(1) checks
    val favoriteIds: StateFlow<Set<Int>> = repository.allItemsStateFlow()
        .map { list -> list.map { it.duaId }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Current viewed Dua in detail sheet
    val currentDuaId = MutableStateFlow<Int?>(null)

    // Active viewed Dua object
    val currentDua: StateFlow<Dua?> = currentDuaId
        .map { id -> if (id != null) DuaData.list.find { it.id == id } else null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Active repetition counter for the currently viewed Dua
    val activeCounterValue: StateFlow<Int> = currentDuaId
        .flatMapLatest { id ->
            if (id != null) {
                val defaultRep = DuaData.list.find { it.id == id }?.defaultRepetitions ?: 1
                repository.getCounter(id).map { counter ->
                    counter?.count ?: defaultRep
                }
            } else {
                flowOf(1)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1
        )

    // Combined list of Duas based on search, category, favorites, and recorded-audio filters
    val filteredDuas: StateFlow<List<Dua>> = combine(
        searchQuery,
        selectedCategory,
        favoritesOnly,
        audioOnly,
        favoriteIds
    ) { query, category, favsOnly, mp3Only, favIds ->
        DuaData.list.filter { dua ->
            // Search filter (Somali title, Somali translation, Arabic, English, subtitle, and reference)
            val matchesSearch = query.isEmpty() ||
                    dua.title.contains(query, ignoreCase = true) ||
                    dua.somali.contains(query, ignoreCase = true) ||
                    dua.arabic.contains(query, ignoreCase = true) ||
                    (dua.english?.contains(query, ignoreCase = true) == true) ||
                    (dua.subtitle?.contains(query, ignoreCase = true) == true) ||
                    (dua.reference?.contains(query, ignoreCase = true) == true)

            // Category filter
            val matchesCategory = category == null || dua.category == category

            // Favorites filter
            val matchesFavorites = !favsOnly || favIds.contains(dua.id)

            // Recorded MP3 audio filter
            val matchesAudio = !mp3Only || dua.hasRecordedAudio

            matchesSearch && matchesCategory && matchesFavorites && matchesAudio
        }
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DuaData.list
    )

    // Toggle Favorite
    fun toggleFavorite(duaId: Int) {
        viewModelScope.launch {
            if (favoriteIds.value.contains(duaId)) {
                repository.removeFavorite(duaId)
            } else {
                repository.addFavorite(duaId)
            }
        }
    }

    // Decrement repetition counter for a specific Dua
    fun decrementCounter(duaId: Int, defaultMax: Int) {
        viewModelScope.launch {
            val currentVal = activeCounterValue.value
            if (currentVal > 0) {
                repository.saveCounter(duaId, currentVal - 1)
            }
        }
    }

    // Reset repetition counter for a specific Dua back to default
    fun resetCounter(duaId: Int) {
        viewModelScope.launch {
            repository.resetCounter(duaId)
        }
    }

    // Font size modifiers
    fun changeFontSize(isArabic: Boolean, increase: Boolean) {
        if (isArabic) {
            val current = arabicFontSize.value
            if (increase && current < 40f) arabicFontSize.value = current + 2f
            if (!increase && current > 18f) arabicFontSize.value = current - 2f
        } else {
            val current = somaliFontSize.value
            if (increase && current < 28f) somaliFontSize.value = current + 2f
            if (!increase && current > 12f) somaliFontSize.value = current - 2f
        }
    }

    // Theme changer
    fun setTheme(theme: String) {
        selectedTheme.value = theme
    }

    // Helper to get raw favorite items from repository
    private fun XisnulMuslimRepository.allItemsStateFlow() = allFavorites
}

class DuaViewModelFactory(private val repository: XisnulMuslimRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DuaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DuaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
