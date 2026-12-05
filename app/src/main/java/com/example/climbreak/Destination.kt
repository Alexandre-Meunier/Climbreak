package com.example.climbreak

enum class Destination(
    val route: String,
    val label: String,
    val icon: Int,
    val contentDescription: String
) {
    MAP("carte", "Carte", R.drawable.ic_map, "Carte"),
    PROJECTS("projets", "Projets", R.drawable.ic_climbing_hold, "Projets"),
}