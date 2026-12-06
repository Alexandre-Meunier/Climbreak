package com.example.climbreak

import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.ui.detail.DetailSalleUiState
import com.example.climbreak.ui.detail.DetailSalleViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class DetailSalleViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val lundi15h = { 1 to 15 * 60 }

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun salleAvecProjets_etatSucces() = runTest(dispatcher) {
        val horaires = listOf(Horaire("a", jour = 1, ouverture = 9 * 60, fermeture = 23 * 60))
        val vm = DetailSalleViewModel(
            "a",
            FakeSalleRepository(listOf(salleDeTest("a")), horaires = horaires),
            FakeBlocVoieRepository(listOf(blocDeTest("a"), blocDeTest("autre-salle"))),
            lundi15h,
        )
        advanceUntilIdle()

        val etat = vm.uiState.value as DetailSalleUiState.Succes
        assertEquals("a", etat.salle.id)
        assertEquals(1, etat.blocsVoies.size) // seulement les projets de cette salle
        assertEquals(EtatOuverture.Ouvert(23 * 60), etat.etat)
    }

    @Test
    fun salleSansProjet_listeVide() = runTest(dispatcher) {
        val vm = DetailSalleViewModel("a", FakeSalleRepository(listOf(salleDeTest("a"))), FakeBlocVoieRepository(), lundi15h)
        advanceUntilIdle()

        val etat = vm.uiState.value as DetailSalleUiState.Succes
        assertTrue(etat.blocsVoies.isEmpty())
    }

    @Test
    fun salleInconnue_etatErreur() = runTest(dispatcher) {
        val vm = DetailSalleViewModel("inconnue", FakeSalleRepository(listOf(salleDeTest("a"))), FakeBlocVoieRepository(), lundi15h)
        advanceUntilIdle()

        assertTrue(vm.uiState.value is DetailSalleUiState.Erreur)
    }

    @Test
    fun baseIllisible_etatErreur() = runTest(dispatcher) {
        val vm = DetailSalleViewModel("a", FakeSalleRepository(echecLecture = true), FakeBlocVoieRepository(), lundi15h)
        advanceUntilIdle()

        assertTrue(vm.uiState.value is DetailSalleUiState.Erreur)
    }

    @Test
    fun basculerSuivi_laSalleDevientSuivie() = runTest(dispatcher) {
        val vm = DetailSalleViewModel("a", FakeSalleRepository(listOf(salleDeTest("a"))), FakeBlocVoieRepository(), lundi15h)
        advanceUntilIdle()

        vm.basculerSuivi()
        advanceUntilIdle()

        assertTrue((vm.uiState.value as DetailSalleUiState.Succes).salle.suivie)
    }
}
