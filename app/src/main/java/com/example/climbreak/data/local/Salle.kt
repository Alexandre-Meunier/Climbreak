package com.example.climbreak.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salles")
data class Salle(
    @PrimaryKey val id: String,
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
    val suivie: Boolean = false
)