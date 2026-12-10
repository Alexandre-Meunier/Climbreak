package com.example.climbreak.data

import android.content.Context
import androidx.room.Room
import com.example.climbreak.data.local.AppDatabase
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.RoomBlocVoieRepository
import com.example.climbreak.data.repository.RoomSalleRepository
import com.example.climbreak.data.repository.SalleRepository

class AppContainer(context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "climbreak.db"
    ).addMigrations(AppDatabase.MIGRATION_2_3).build()

    val salleRepository: SalleRepository = RoomSalleRepository(
        dao = database.salleDao(),
        horaireDao = database.horaireDao(),
        importer = SalleImporter(context.applicationContext, database)
    )

    val blocVoieRepository: BlocVoieRepository = RoomBlocVoieRepository(
        dao = database.blocVoieDao()
    )
}