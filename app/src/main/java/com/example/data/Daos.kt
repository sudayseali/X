package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_duas ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteDua>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteDua)

    @Query("DELETE FROM favorite_duas WHERE duaId = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_duas WHERE duaId = :id)")
    fun isFavorite(id: Int): Flow<Boolean>
}

@Dao
interface CounterDao {
    @Query("SELECT * FROM dua_counters WHERE duaId = :id")
    fun getCounterById(id: Int): Flow<DuaCounter?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCounter(counter: DuaCounter)

    @Query("DELETE FROM dua_counters WHERE duaId = :id")
    suspend fun deleteCounterById(id: Int)

    @Query("DELETE FROM dua_counters")
    suspend fun clearAllCounters()
}
