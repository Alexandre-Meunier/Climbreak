package com.example.climbreak.data

import android.content.Context
import androidx.room.withTransaction
import com.example.climbreak.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class SalleImporter(
    private val context: Context,
    private val database: AppDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun importerSiVide() {
        withContext(Dispatchers.IO) {
            if (database.salleDao().count() > 0) return@withContext
            val texte = context.assets.open("salles.json").bufferedReader().use { it.readText() }
            val salles = json.decodeFromString(ListSerializer(SalleJson.serializer()), texte)

            database.withTransaction {
                database.salleDao().insertAll(salles.map { it.versSalle() })
                database.horaireDao().insertAll(salles.flatMap { it.versHoraires() })
            }
        }
    }
}