package com.example.climbreak.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SalleDao {
    @Query("SELECT * FROM salles ORDER BY name")
    fun observeAll(): Flow<List<Salle>>

    @Query("SELECT * FROM salles WHERE suivie = 1 ORDER BY name")
    fun observeSuivies(): Flow<List<Salle>>

    @Query("SELECT * FROM salles WHERE id = :id")
    fun observeById(id: String): Flow<Salle?>

    @Query("UPDATE salles SET suivie = :suivie WHERE id = :id")
    suspend fun setSuivie(id: String, suivie: Boolean)

    @Query("SELECT COUNT(*) FROM salles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(salles: List<Salle>)
}