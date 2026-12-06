package com.example.climbreak.data

import com.example.climbreak.data.local.Horaire
import java.util.Calendar

sealed interface EtatOuverture {
    data class Ouvert(val fermeture: Int) : EtatOuverture
    data class Ferme(val jour: Int, val ouverture: Int) : EtatOuverture
    data object Inconnu : EtatOuverture
}

fun estOuverte(horaires: List<Horaire>, jour: Int, minutes: Int): Boolean =
    horaires.any { it.jour == jour && minutes >= it.ouverture && minutes < it.fermeture }

fun etatOuverture(horaires: List<Horaire>, jour: Int, minutes: Int): EtatOuverture {
    val plageEnCours = horaires.firstOrNull {
        it.jour == jour && minutes >= it.ouverture && minutes < it.fermeture
    }
    if (plageEnCours != null) return EtatOuverture.Ouvert(plageEnCours.fermeture)

    for (decalage in 0..7) {
        val j = (jour - 1 + decalage) % 7 + 1
        val prochaine = horaires
            .filter { it.jour == j && (decalage > 0 || it.ouverture > minutes) }
            .minByOrNull { it.ouverture }
        if (prochaine != null) return EtatOuverture.Ferme(j, prochaine.ouverture)
    }
    return EtatOuverture.Inconnu
}

fun maintenant(): Pair<Int, Int> {
    val c = Calendar.getInstance()
    val jour = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1 // Inverse car le calendrier est différent (dimanche = 1 … samedi = 7) & nous (lundi = 1 … dimanche = 7)
    val minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    return jour to minutes
}

fun estOuverteMaintenant(horaires: List<Horaire>): Boolean {
    val (jour, minutes) = maintenant()
    return estOuverte(horaires, jour, minutes)
}

private val JOURS = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")

fun nomDuJour(jour: Int): String = JOURS[jour - 1]

fun formatHeure(minutes: Int): String {
    if (minutes == 0 || minutes == 24 * 60) return "minuit"
    val h = minutes / 60
    val m = minutes % 60
    return if (m == 0) "${h}h" else "${h}h" + m.toString().padStart(2, '0')
}

fun texteEtat(etat: EtatOuverture, jourActuel: Int): String = when (etat) {
    is EtatOuverture.Ouvert -> "Ferme à ${formatHeure(etat.fermeture)}"
    is EtatOuverture.Ferme ->
        if (etat.jour == jourActuel) "Ouvre à ${formatHeure(etat.ouverture)}"
        else "Ouvre ${nomDuJour(etat.jour)} à ${formatHeure(etat.ouverture)}"
    EtatOuverture.Inconnu -> "Horaires inconnus"
}
