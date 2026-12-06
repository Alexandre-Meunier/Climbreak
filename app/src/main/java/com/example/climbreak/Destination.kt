package com.example.climbreak

enum class Destination(
    val route: String,
    val label: String,
    val icon: Int,
    val contentDescription: String
) {
    MAP("carte", "Carte", R.drawable.ic_map, "Carte"),
    MES_SALLES("mes-salles", "Mes salles", R.drawable.ic_heart, "Mes salles"),
    PROJECTS("projets", "Mes projets", R.drawable.ic_climbing_hold, "Mes projets"),
}