package com.example.climbreak.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Salle::class, BlocVoie::class, Horaire::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun salleDao(): SalleDao
    abstract fun blocVoieDao(): BlocVoieDao
    abstract fun horaireDao(): HoraireDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocs_voies ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}