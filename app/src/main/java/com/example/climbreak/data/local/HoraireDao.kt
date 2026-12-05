package com.example.climbreak.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HoraireDao {
    @Insert
    suspend fun insertAll(horaires: List<Horaire>)

    @Query("SELECT * FROM horaires WHERE salleId = :salleId ORDER BY jour")
    fun observeBySalle(salleId: String): Flow<List<Horaire>>

    @Query("SELECT * FROM horaires")
    fun observeAll(): Flow<List<Horaire>>
}