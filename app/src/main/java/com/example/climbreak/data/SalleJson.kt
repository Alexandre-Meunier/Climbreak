package com.example.climbreak.data

import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle
import kotlinx.serialization.Serializable

@Serializable
data class HoraireJson(
    val jours: List<Int>,
    val ouverture: String,   // "07:00"
    val fermeture: String    // "24:00"
)

@Serializable
data class SalleJson(
    val id: String,
    val name: String,
    val brand: String,
    val district: String,
    val address: String,
    val postcode: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val website: String,
    val openingHours: String,
    val bouldering: Boolean,
    val routes: Boolean,
    val imageName: String,
    val horaires: List<HoraireJson>
) {
    fun versSalle() = Salle(
        id = id, name = name, brand = brand, district = district,
        address = address, postcode = postcode, city = city,
        latitude = latitude, longitude = longitude, website = website,
        openingHours = openingHours, bouldering = bouldering,
        routes = routes, imageName = imageName
    )

    fun versHoraires(): List<Horaire> = horaires.flatMap { plage ->
        plage.jours.map { jour ->
            Horaire(
                salleId = id,
                jour = jour,
                ouverture = enMinutes(plage.ouverture),
                fermeture = enMinutes(plage.fermeture)
            )
        }
    }
}

/** "07:30" → 450 */
private fun enMinutes(heure: String): Int {
    val (h, m) = heure.split(":").map { it.toInt() }
    return h * 60 + m
}