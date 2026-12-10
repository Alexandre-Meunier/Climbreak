package com.example.climbreak

import com.example.climbreak.ui.projet.DetailProjetUiState
import com.example.climbreak.ui.projet.DetailProjetViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class DetailProjetViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val projet = blocDeTest("a", name = "Le jaune")

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun projetExistant_etatSuccesAvecSaSalle() = runTest(dispatcher) {
        val vm = DetailProjetViewModel(
            projet.id,
            FakeBlocVoieRepository(listOf(projet)),
            FakeSalleRepository(listOf(salleDeTest("a"))),
        )
        advanceUntilIdle()

        val etat = vm.uiState.value as DetailProjetUiState.Succes
        assertEquals("Le jaune", etat.projet.name)
        assertEquals("a", etat.salle.id)
    }

    @Test
    fun projetInconnu_etatErreur() = runTest(dispatcher) {
        val vm = DetailProjetViewModel("inconnu", FakeBlocVoieRepository(), FakeSalleRepository(listOf(salleDeTest("a"))))
        advanceUntilIdle()

        assertTrue(vm.uiState.value is DetailProjetUiState.Erreur)
    }

    @Test
    fun enregistrerNotes_lesNotesSontGardees() = runTest(dispatcher) {
        val vm = DetailProjetViewModel(
            projet.id,
            FakeBlocVoieRepository(listOf(projet)),
            FakeSalleRepository(listOf(salleDeTest("a"))),
        )
        advanceUntilIdle()

        vm.enregistrerNotes("Talon à gauche")
        advanceUntilIdle()

        val etat = vm.uiState.value as DetailProjetUiState.Succes
        assertEquals("Talon à gauche", etat.projet.notes)
    }

    @Test
    fun supprimer_etatSupprimeEtProjetEfface() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository(listOf(projet))
        val vm = DetailProjetViewModel(projet.id, repo, FakeSalleRepository(listOf(salleDeTest("a"))))
        advanceUntilIdle()

        vm.supprimer()
        advanceUntilIdle()

        assertEquals(DetailProjetUiState.Supprime, vm.uiState.value)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }
}
