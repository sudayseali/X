package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_duas")
data class FavoriteDua(
    @PrimaryKey val duaId: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dua_counters")
data class DuaCounter(
    @PrimaryKey val duaId: Int,
    val count: Int,
    val updatedAt: Long = System.currentTimeMillis()
)
