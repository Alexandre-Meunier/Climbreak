package com.example.climbreak.data

import com.example.climbreak.data.local.Horaire
import java.util.Calendar

fun estOuverte(horaires: List<Horaire>, jour: Int, minutes: Int): Boolean =
    horaires.any { it.jour == jour && minutes >= it.ouverture && minutes < it.fermeture }

fun estOuverteMaintenant(horaires: List<Horaire>): Boolean {
    val c = Calendar.getInstance()
    val jour = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1 // Inverse car le calendrier est différent (dimanche = 1 … samedi = 7) & nous (lundi = 1 … dimanche = 7)
    val minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    return estOuverte(horaires, jour, minutes)
}