package com.example.climbreak

import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.repository.SalleRepository
import com.example.climbreak.ui.carte.CarteUiState
import com.example.climbreak.ui.carte.CarteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeSalleRepository(
    private val salles: List<Salle> = emptyList(),
    private val echecImport: Boolean = false,
) : SalleRepository {
    override fun observeSalles(): Flow<List<Salle>> = flowOf(salles)
    override fun observeSallesSuivies(): Flow<List<Salle>> = flowOf(salles.filter { it.suivie })
    override fun observeSalle(id: String): Flow<Salle?> = flowOf(salles.find { it.id == id })
    override fun observeHoraires(salleId: String): Flow<List<Horaire>> = flowOf(emptyList())
    override suspend fun setSuivie(id: String, suivie: Boolean) {}
    override suspend fun initialiser() {
        if (echecImport) throw IllegalStateException("JSON illisible")
    }
}

fun salleDeTest(id: String) = Salle(
    id = id, name = "Salle $id", brand = "Test", district = "Paris 1er",
    address = "1 rue Test", postcode = "75001", city = "Paris",
    latitude = 48.86, longitude = 2.35, website = "https://exemple.fr",
    openingHours = "Tous les jours 9h-23h", bouldering = true, routes = false,
    imageName = "salle_generique"
)

@OptIn(ExperimentalCoroutinesApi::class)
class CarteViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun avecDesSalles_etatSucces() = runTest(dispatcher) {
        val vm = CarteViewModel(FakeSalleRepository(listOf(salleDeTest("a"), salleDeTest("b"))))
        advanceUntilIdle()
        val etat = vm.uiState.value
        assertTrue(etat is CarteUiState.Succes)
        assertEquals(2, (etat as CarteUiState.Succes).salles.size)
    }

    @Test
    fun sansSalle_etatVide() = runTest(dispatcher) {
        val vm = CarteViewModel(FakeSalleRepository(emptyList()))
        advanceUntilIdle()
        assertEquals(CarteUiState.Vide, vm.uiState.value)
    }

    @Test
    fun importEnEchec_etatErreur() = runTest(dispatcher) {
        val vm = CarteViewModel(FakeSalleRepository(echecImport = true))
        advanceUntilIdle()
        assertTrue(vm.uiState.value is CarteUiState.Erreur)
    }
}