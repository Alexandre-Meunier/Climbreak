package com.example.climbreak

import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeSalleRepository(
    salles: List<Salle> = emptyList(),
    private val echecImport: Boolean = false,
    private val horaires: List<Horaire> = emptyList(),
    private val echecLecture: Boolean = false,
) : SalleRepository {
    private val salles = MutableStateFlow(salles)

    private fun <T> lire(source: Flow<T>): Flow<T> =
        if (echecLecture) flow { throw IllegalStateException("base illisible") } else source

    override fun observeSalles(): Flow<List<Salle>> = lire(salles)
    override fun observeSallesSuivies(): Flow<List<Salle>> = lire(salles.map { liste -> liste.filter { it.suivie } })
    override fun observeSalle(id: String): Flow<Salle?> = lire(salles.map { liste -> liste.find { it.id == id } })
    override fun observeHoraires(salleId: String): Flow<List<Horaire>> =
        lire(flowOf(horaires.filter { it.salleId == salleId }))

    override suspend fun setSuivie(id: String, suivie: Boolean) {
        salles.update { liste -> liste.map { if (it.id == id) it.copy(suivie = suivie) else it } }
    }

    override suspend fun initialiser() {
        if (echecImport) throw IllegalStateException("JSON illisible")
    }
}

class FakeBlocVoieRepository(
    blocsVoies: List<BlocVoie> = emptyList(),
    private val echecLecture: Boolean = false,
) : BlocVoieRepository {
    private val blocsVoies = MutableStateFlow(blocsVoies)

    private fun <T> lire(source: Flow<T>): Flow<T> =
        if (echecLecture) flow { throw IllegalStateException("base illisible") } else source

    override fun observeAllBlocsVoies(): Flow<List<BlocVoie>> = lire(blocsVoies)
    override fun observeBlocsVoies(salleId: String): Flow<List<BlocVoie>> =
        lire(blocsVoies.map { liste -> liste.filter { it.salleId == salleId } })
    override fun observeBlocVoie(id: String): Flow<BlocVoie?> =
        lire(blocsVoies.map { liste -> liste.find { it.id == id } })
    override suspend fun getBlocVoie(id: String): BlocVoie? = blocsVoies.value.find { it.id == id }
    override suspend fun enregistrer(blocVoie: BlocVoie) {
        blocsVoies.update { liste -> liste.filter { it.id != blocVoie.id } + blocVoie }
    }
    override suspend fun supprimer(blocVoie: BlocVoie) {
        blocsVoies.update { liste -> liste.filter { it.id != blocVoie.id } }
    }
}

fun salleDeTest(id: String, suivie: Boolean = false) = Salle(
    id = id, name = "Salle $id", brand = "Test", district = "Paris 1er",
    address = "1 rue Test", postcode = "75001", city = "Paris",
    latitude = 48.86, longitude = 2.35, website = "https://exemple.fr",
    openingHours = "Tous les jours 9h-23h", bouldering = true, routes = false,
    imageName = "salle_generique", suivie = suivie
)

fun blocDeTest(salleId: String, name: String = "Le jaune") =
    BlocVoie(salleId = salleId, type = TypeBlocVoie.BLOC, name = name, cotation = "Jaune")
