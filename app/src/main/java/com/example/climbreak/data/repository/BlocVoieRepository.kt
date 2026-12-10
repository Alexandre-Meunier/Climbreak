package com.example.climbreak.data.repository

import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.BlocVoieDao
import kotlinx.coroutines.flow.Flow

interface BlocVoieRepository {
    fun observeAllBlocsVoies(): Flow<List<BlocVoie>>
    fun observeBlocsVoies(salleId: String): Flow<List<BlocVoie>>
    fun observeBlocVoie(id: String): Flow<BlocVoie?>
    suspend fun getBlocVoie(id: String): BlocVoie?
    suspend fun enregistrer(blocVoie: BlocVoie)
    suspend fun supprimer(blocVoie: BlocVoie)
}

class RoomBlocVoieRepository(
    private val dao: BlocVoieDao
) : BlocVoieRepository {
    override fun observeAllBlocsVoies(): Flow<List<BlocVoie>> = dao.observeAll()
    override fun observeBlocsVoies(salleId: String): Flow<List<BlocVoie>> = dao.observeBySalle(salleId)
    override fun observeBlocVoie(id: String): Flow<BlocVoie?> = dao.observeById(id)
    override suspend fun getBlocVoie(id: String): BlocVoie? = dao.getById(id)
    override suspend fun enregistrer(blocVoie: BlocVoie) = dao.upsert(blocVoie)
    override suspend fun supprimer(blocVoie: BlocVoie) = dao.delete(blocVoie)
}