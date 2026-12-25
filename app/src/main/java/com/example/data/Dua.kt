package com.example.data

data class Dua(
    val id: Int,
    val title: String,
    val arabic: String,
    val somali: String,
    val category: String,
    val defaultRepetitions: Int = 1,
    val audioFile: String? = null,
    val reference: String? = null,
    val english: String? = null,
    val hisnulId: Int? = null,
    val groupId: Int? = null,
    val subtitle: String? = null
) {
    val hasRecordedAudio: Boolean
        get() = !audioFile.isNullOrBlank()
}

data class DuaGroup(
    val id: Int,
    val title: String,
    val categoryId: Int,
    val somaliCategory: String
)
