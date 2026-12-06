package com.example.climbreak

import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.estOuverte
import com.example.climbreak.data.etatOuverture
import com.example.climbreak.data.formatHeure
import com.example.climbreak.data.local.Horaire
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OuvertureTest {
    // Karma : lundi 14h-23h, mardi 9h-23h
    private val karma = listOf(
        Horaire("karma", jour = 1, ouverture = 14 * 60, fermeture = 23 * 60),
        Horaire("karma", jour = 2, ouverture = 9 * 60, fermeture = 23 * 60)
    )

    @Test fun lundiMatin_ferme() = assertFalse(estOuverte(karma, jour = 1, minutes = 10 * 60))
    @Test fun lundiApresMidi_ouvert() = assertTrue(estOuverte(karma, jour = 1, minutes = 15 * 60))
    @Test fun aLHeureDeFermeture_ferme() = assertFalse(estOuverte(karma, jour = 2, minutes = 23 * 60))
    @Test fun jourSansHoraire_ferme() = assertFalse(estOuverte(karma, jour = 7, minutes = 12 * 60))

    @Test fun ouvert_donneLHeureDeFermeture() =
        assertEquals(EtatOuverture.Ouvert(23 * 60), etatOuverture(karma, jour = 1, minutes = 15 * 60))

    @Test fun fermeLeMatin_rouvreLeJourMeme() =
        assertEquals(EtatOuverture.Ferme(1, 14 * 60), etatOuverture(karma, jour = 1, minutes = 10 * 60))

    @Test fun fermeLeSoir_rouvreLeLendemain() =
        assertEquals(EtatOuverture.Ferme(2, 9 * 60), etatOuverture(karma, jour = 1, minutes = 23 * 60 + 30))

    @Test fun dimanche_rouvreLundi() =
        assertEquals(EtatOuverture.Ferme(1, 14 * 60), etatOuverture(karma, jour = 7, minutes = 12 * 60))

    @Test fun sansHoraires_inconnu() =
        assertEquals(EtatOuverture.Inconnu, etatOuverture(emptyList(), jour = 1, minutes = 0))

    @Test fun formatHeure_cas() {
        assertEquals("7h30", formatHeure(450))
        assertEquals("23h", formatHeure(23 * 60))
        assertEquals("minuit", formatHeure(24 * 60))
    }
}
