package com.example.climbreak.data.repository

import com.example.climbreak.data.SalleImporter
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.HoraireDao
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.local.SalleDao
import kotlinx.coroutines.flow.Flow

interface SalleRepository {
    fun observeSalles(): Flow<List<Salle>>
    fun observeSallesSuivies(): Flow<List<Salle>>
    fun observeSalle(id: String): Flow<Salle?>
    fun observeHoraires(salleId: String): Flow<List<Horaire>>
    suspend fun setSuivie(id: String, suivie: Boolean)
    suspend fun initialiser()
}

class RoomSalleRepository(
    private val dao: SalleDao,
    private val horaireDao: HoraireDao,
    private val importer: SalleImporter
) : SalleRepository {
    override fun observeSalles(): Flow<List<Salle>> = dao.observeAll()
    override fun observeSallesSuivies(): Flow<List<Salle>> = dao.observeSuivies()
    override fun observeSalle(id: String): Flow<Salle?> = dao.observeById(id)
    override fun observeHoraires(salleId: String): Flow<List<Horaire>> = horaireDao.observeBySalle(salleId)
    override suspend fun setSuivie(id: String, suivie: Boolean) = dao.setSuivie(id, suivie)
    override suspend fun initialiser() = importer.importerSiVide()
}