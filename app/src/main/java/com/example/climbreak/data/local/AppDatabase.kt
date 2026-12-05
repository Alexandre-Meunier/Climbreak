package com.example.climbreak.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Salle::class, BlocVoie::class, Horaire::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun salleDao(): SalleDao
    abstract fun blocVoieDao(): BlocVoieDao
    abstract fun horaireDao(): HoraireDao
}