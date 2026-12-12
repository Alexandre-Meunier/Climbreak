package com.example.climbreak

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/*
* Destination:
*   - route: correspond à la route qu'android doit prendre pour accéder à la page
*   - labelRes: Numéro du string dans les ressources, de type @StringRes
*   - icon: Numéro du string dans les ressources, de type @DrawableRes
*   - contentDescriptionRes: Numéro du string dans les ressources, de type @StringRes
*/
enum class Destination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val icon: Int,
    @StringRes val contentDescriptionRes: Int
) {
    MAP("carte", R.string.nav_carte, R.drawable.ic_map, R.string.nav_carte),
    MES_SALLES("mes-salles", R.string.nav_mes_salles, R.drawable.ic_heart, R.string.nav_mes_salles),
    PROJECTS("projets", R.string.nav_mes_projets, R.drawable.ic_climbing_hold, R.string.nav_mes_projets),
}
