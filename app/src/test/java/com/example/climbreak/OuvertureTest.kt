package com.example.climbreak

import com.example.climbreak.data.estOuverte
import com.example.climbreak.data.local.Horaire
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
}