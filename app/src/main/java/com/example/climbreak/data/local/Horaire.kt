package com.example.climbreak.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "horaires",
    primaryKeys = ["salleId", "jour"],
    foreignKeys = [ForeignKey(
        entity = Salle::class,
        parentColumns = ["id"],
        childColumns = ["salleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("salleId")]
)
data class Horaire(
    val salleId: String,
    val jour: Int,        // 1 = lundi … 7 = dimanche
    val ouverture: Int,   // minutes depuis minuit : 7h00 = 420
    val fermeture: Int    // minuit = 1440
)