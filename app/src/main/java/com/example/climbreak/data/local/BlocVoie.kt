package com.example.climbreak.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class TypeBlocVoie { BLOC, VOIE }

@Entity(
    tableName = "blocs_voies",
    foreignKeys = [ForeignKey(
        entity = Salle::class,
        parentColumns = ["id"],
        childColumns = ["salleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("salleId")]
)
data class BlocVoie(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val salleId: String,
    val type: TypeBlocVoie,
    val name: String,
    val cotation: String,
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)