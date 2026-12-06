package com.example.climbreak

import com.example.climbreak.ui.messalles.MesSallesUiState
import com.example.climbreak.ui.messalles.MesSallesViewModel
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
class MesSallesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun seulementLesSallesSuivies_etatSucces() = runTest(dispatcher) {
        val repo = FakeSalleRepository(listOf(salleDeTest("a", suivie = true), salleDeTest("b")))
        val vm = MesSallesViewModel(repo)
        advanceUntilIdle()

        val etat = vm.uiState.value as MesSallesUiState.Succes
        assertEquals(listOf("a"), etat.salles.map { it.id })
    }

    @Test
    fun aucuneSalleSuivie_etatVide() = runTest(dispatcher) {
        val vm = MesSallesViewModel(FakeSalleRepository(listOf(salleDeTest("a"))))
        advanceUntilIdle()

        assertEquals(MesSallesUiState.Vide, vm.uiState.value)
    }

    @Test
    fun baseIllisible_etatErreur() = runTest(dispatcher) {
        val vm = MesSallesViewModel(FakeSalleRepository(echecLecture = true))
        advanceUntilIdle()

        assertTrue(vm.uiState.value is MesSallesUiState.Erreur)
    }

    @Test
    fun nePlusSuivre_laSalleDisparait() = runTest(dispatcher) {
        val vm = MesSallesViewModel(FakeSalleRepository(listOf(salleDeTest("a", suivie = true))))
        advanceUntilIdle()

        vm.nePlusSuivre("a")
        advanceUntilIdle()

        assertEquals(MesSallesUiState.Vide, vm.uiState.value)
    }
}
