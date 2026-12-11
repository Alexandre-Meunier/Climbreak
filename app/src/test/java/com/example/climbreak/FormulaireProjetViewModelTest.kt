package com.example.climbreak

import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.ui.projet.FormulaireProjetUiState
import com.example.climbreak.ui.projet.FormulaireProjetViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.After
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormulaireProjetViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    // ---- Helpers ----

    /** VM en mode création, avec une salle "a" disponible. charger() s'exécute via advanceUntilIdle(). */
    private fun vmCreation(
        repo: FakeBlocVoieRepository = FakeBlocVoieRepository(),
        salles: List<com.example.climbreak.data.local.Salle> = listOf(salleDeTest("a")),
    ) = FormulaireProjetViewModel(null, null, repo, FakeSalleRepository(salles))

    private fun succes(vm: FormulaireProjetViewModel) =
        vm.uiState.value as FormulaireProjetUiState.Succes

    // ---- A. Validation : refus, rien enregistré ----

    @Test
    fun nomVide_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setNom("")
        vm.setCotation("Jaune")
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.nom != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    @Test
    fun nomTropLong_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setNom("a".repeat(41)) // 1 de trop : la règle est 1 à 40 caractères
        vm.setCotation("Jaune")
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.nom != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    @Test
    fun cotationManquante_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setNom("Le jaune")
        vm.setCotation("")
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.cotation != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    @Test
    fun salleManquante_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo) // salleId initial : null
        advanceUntilIdle()

        vm.setNom("Le jaune")
        vm.setCotation("Jaune")
        // pas de setSalle : aucune salle choisie
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.salle != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    @Test
    fun cotationVoieSurUnBloc_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setNom("Le jaune")
        vm.setCotation("4a") // une cotation de voie, pas une couleur
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.cotation != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    @Test
    fun cotationBlocSurUneVoie_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setType(TypeBlocVoie.VOIE)
        vm.setNom("La voie bleue")
        vm.setCotation("Jaune") // une couleur, pas une cotation française
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        assertTrue(succes(vm).erreurs.cotation != null)
        assertTrue(repo.observeAllBlocsVoies().first().isEmpty())
    }

    // ---- B. Enregistrement réussi ----

    @Test
    fun parametresValides_creeLeProjetNomTrimme() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository()
        val vm = vmCreation(repo)
        advanceUntilIdle()

        vm.setNom("  Le jaune  ") // espaces de début et de fin à retirer
        vm.setCotation("Jaune")
        vm.setSalle("a")
        vm.enregistrer()
        advanceUntilIdle()

        val enregistres = repo.observeAllBlocsVoies().first()
        assertEquals(1, enregistres.size)
        assertEquals("Le jaune", enregistres[0].name)
        assertEquals("Jaune", enregistres[0].cotation)
        assertEquals(TypeBlocVoie.BLOC, enregistres[0].type)
        assertEquals("a", enregistres[0].salleId)
        assertNull(succes(vm).erreurs.nom)
        assertNull(succes(vm).erreurs.cotation)
    }

    @Test
    fun baseIllisible_etatErreur() = runTest(dispatcher) {
        val vm = FormulaireProjetViewModel(
            null, null,
            FakeBlocVoieRepository(),
            FakeSalleRepository(echecLecture = true),
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value is FormulaireProjetUiState.Erreur)
    }

    // ---- C. Le type ----

    @Test
    fun changerType_reinitialiseLaCotation() = runTest(dispatcher) {
        val vm = vmCreation()
        advanceUntilIdle()

        vm.setCotation("Jaune")
        vm.setType(TypeBlocVoie.VOIE)

        val etat = succes(vm)
        assertEquals(TypeBlocVoie.VOIE, etat.type)
        assertEquals("", etat.cotation) // l'ancienne cotation ne survit pas au changement de liste
    }

    @Test
    fun setType_enModification_refuse() = runTest(dispatcher) {
        val repo = FakeBlocVoieRepository(listOf(blocDeTest("a")))
        val vm = FormulaireProjetViewModel(
            blocDeTest("a").id, null, repo, FakeSalleRepository(listOf(salleDeTest("a")))
        )
        advanceUntilIdle()

        vm.setType(TypeBlocVoie.VOIE)

        assertEquals(TypeBlocVoie.BLOC, succes(vm).type) // type figé après création
    }

    // ---- D. Modification d'un projet existant ----

    @Test
    fun charger_modification_preRemplitLesChamps() = runTest(dispatcher) {
        val original = blocDeTest("a", name = "Le jaune")
        val repo = FakeBlocVoieRepository(listOf(original))
        val vm = FormulaireProjetViewModel(
            original.id, null, repo, FakeSalleRepository(listOf(salleDeTest("a")))
        )
        advanceUntilIdle()

        val etat = succes(vm)
        assertTrue(etat.modeModification)
        assertEquals("Le jaune", etat.nom)
        assertEquals("Jaune", etat.cotation)
        assertEquals(TypeBlocVoie.BLOC, etat.type)
        assertEquals("a", etat.salleId)
    }

    @Test
    fun modifierUnChamp_conserveLeReste() = runTest(dispatcher) {
        val original = blocDeTest("a", name = "Le jaune").copy(notes = "Talon")
        val repo = FakeBlocVoieRepository(listOf(original))
        val vm = FormulaireProjetViewModel(
            original.id, null, repo, FakeSalleRepository(listOf(salleDeTest("a")))
        )
        advanceUntilIdle()

        vm.setNom("Le bleu")
        vm.enregistrer()
        advanceUntilIdle()

        val enregistres = repo.observeAllBlocsVoies().first()
        assertEquals(1, enregistres.size)                  // pas de doublon
        assertEquals(original.id, enregistres[0].id)       // même projet
        assertEquals("Le bleu", enregistres[0].name)       // champ modifié
        assertEquals("Jaune", enregistres[0].cotation)        // cotation inchangée
        assertEquals("Talon", enregistres[0].notes)        // notes intactes
        assertNotEquals(0L, enregistres[0].createdAt)      // date de création conservée
    }
}
