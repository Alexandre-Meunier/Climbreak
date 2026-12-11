package com.example.climbreak

import com.example.climbreak.ui.projet.ListeProjetsUiState
import com.example.climbreak.ui.projet.ListeProjetsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.After
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListeProjetsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun avecDesProjets_etatSucces() = runTest(dispatcher) {
        val vm = ListeProjetsViewModel(
            FakeBlocVoieRepository(listOf(blocDeTest("a"), blocDeTest("a", name = "Le bleu")))
        )
        advanceUntilIdle()

        val etat = vm.uiState.value as ListeProjetsUiState.Succes
        assertEquals(2, etat.projets.size)
    }

    @Test
    fun sansProjet_etatVide() = runTest(dispatcher) {
        val vm = ListeProjetsViewModel(FakeBlocVoieRepository())
        advanceUntilIdle()

        assertEquals(ListeProjetsUiState.Vide, vm.uiState.value)
    }

    @Test
    fun baseIllisible_etatErreur() = runTest(dispatcher) {
        val vm = ListeProjetsViewModel(FakeBlocVoieRepository(echecLecture = true))
        advanceUntilIdle()

        assertTrue(vm.uiState.value is ListeProjetsUiState.Erreur)
    }

    @Test
    fun unNouveauProjetAjoute_apparaitDansLaListe() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = ListeProjetsViewModel(repo)
        advanceUntilIdle()
        assertEquals(ListeProjetsUiState.Vide, vm.uiState.value)

        repo.enregistrer(blocDeTest("a", name = "Le jaune"))
        advanceUntilIdle()

        val etat = vm.uiState.value as ListeProjetsUiState.Succes
        assertEquals(1, etat.projets.size)
        assertEquals("Le jaune", etat.projets[0].name)
    }
}
