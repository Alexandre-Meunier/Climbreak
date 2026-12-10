package com.example.climbreak.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BlocVoieDao {
    @Query("SELECT * FROM blocs_voies ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BlocVoie>>

    @Query("SELECT * FROM blocs_voies WHERE salleId = :salleId ORDER BY createdAt DESC")
    fun observeBySalle(salleId: String): Flow<List<BlocVoie>>

    @Query("SELECT * FROM blocs_voies WHERE id = :id")
    fun observeById(id: String): Flow<BlocVoie?>

    @Query("SELECT * FROM blocs_voies WHERE id = :id")
    suspend fun getById(id: String): BlocVoie?

    @Upsert
    suspend fun upsert(blocVoie: BlocVoie)

    @Delete
    suspend fun delete(blocVoie: BlocVoie)
}