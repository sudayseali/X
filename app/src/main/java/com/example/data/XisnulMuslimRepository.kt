package com.example.data

import kotlinx.coroutines.flow.Flow

class XisnulMuslimRepository(
    private val favoriteDao: FavoriteDao,
    private val counterDao: CounterDao
) {
    val allFavorites: Flow<List<FavoriteDua>> = favoriteDao.getAllFavorites()

    suspend fun addFavorite(duaId: Int) {
        favoriteDao.insertFavorite(FavoriteDua(duaId = duaId))
    }

    suspend fun removeFavorite(duaId: Int) {
        favoriteDao.deleteFavoriteById(duaId)
    }

    fun isFavorite(duaId: Int): Flow<Boolean> {
        return favoriteDao.isFavorite(duaId)
    }

    fun getCounter(duaId: Int): Flow<DuaCounter?> {
        return counterDao.getCounterById(duaId)
    }

    suspend fun saveCounter(duaId: Int, count: Int) {
        counterDao.saveCounter(DuaCounter(duaId = duaId, count = count))
    }

    suspend fun resetCounter(duaId: Int) {
        counterDao.deleteCounterById(duaId)
    }

    suspend fun clearAllCounters() {
        counterDao.clearAllCounters()
    }
}
