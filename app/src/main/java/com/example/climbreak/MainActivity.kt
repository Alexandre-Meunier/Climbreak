package com.example.climbreak

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.climbreak.ui.projet.FormulaireProjet
import com.example.climbreak.ui.carte.CarteScreen
import com.example.climbreak.ui.detail.DetailSalleScreen
import com.example.climbreak.ui.messalles.MesSallesScreen
import com.example.climbreak.ui.projet.DetailProjetScreen
import com.example.climbreak.ui.projet.ProjectListScreen
import com.example.climbreak.ui.theme.ClimbreakTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClimbreakTheme {
                App()
            }
        }
    }
}


@Composable
fun App() {
    val navController = rememberNavController()
    val startDestination = Destination.MAP
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    val routeActuelle = navController.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(routeActuelle) {
        val onglet = Destination.entries.indexOfFirst { it.route == routeActuelle }
        if (onglet != -1) selectedDestination = onglet
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            selectedDestination = bottomNavigationBars(selectedDestination, navController)
        }
    ) { innerPadding ->
        GetNavHost(navController, startDestination, innerPadding)
    }
}


@Composable
private fun bottomNavigationBars(
    selectedDestination: Int,
    navController: NavHostController
): Int {
    var selectedDestination1 = selectedDestination
    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
        Destination.entries.forEachIndexed { index, destination ->
            NavigationBarItem(
                selected = selectedDestination1 == index,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                    selectedDestination1 = index
                },
                icon = {
                    Icon(
                        painterResource(destination.icon),
                        contentDescription = stringResource(destination.contentDescriptionRes)
                    )
                },
                label = { Text(stringResource(destination.labelRes)) }
            )
        }
    }
    return selectedDestination1
}

@Composable
private fun GetNavHost(
    navController: NavHostController,
    startDestination: Destination,
    innerPadding: PaddingValues
) {
    NavHost(navController = navController, startDestination = startDestination.route) {
        composable(Destination.MAP.route) {
            CarteScreen(
                modifier = Modifier.padding(innerPadding),
                onVoirSalle = { salleId -> navController.navigate("salle/${Uri.encode(salleId)}") }
            )
        }
        composable("salle/{salleId}") { backStackEntry ->
            val salleId = backStackEntry.arguments?.getString("salleId").orEmpty()
            DetailSalleScreen(
                salleId = salleId,
                onRetour = { navController.popBackStack() },
                onVoirProjet = { projetId -> navController.navigate("projets/detail/$projetId") },
                onAjouterProjet = { id ->
                    navController.navigate(
                        "projets/nouveau?salleId=${
                            Uri.encode(
                                id
                            )
                        }"
                    )
                },
                modifier = Modifier.padding(innerPadding),
            )
        }
        composable(Destination.MES_SALLES.route) {
            MesSallesScreen(
                modifier = Modifier.padding(innerPadding),
                onVoirSalle = { salleId -> navController.navigate("salle/${Uri.encode(salleId)}") }
            )
        }
        composable(Destination.PROJECTS.route) {
            ProjectListScreen(
                modifier = Modifier.padding(innerPadding),
                onAjouter = {
                    navController.navigate("projets/nouveau") { launchSingleTop = true }
                },
                onVoirProjet = { projetId -> navController.navigate("projets/detail/$projetId") }
            )
        }
        composable(
            route = "projets/nouveau?salleId={salleId}",
            arguments = listOf(navArgument("salleId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            FormulaireProjet(
                modifier = Modifier.padding(innerPadding),
                salleIdInitial = backStackEntry.arguments?.getString("salleId"),
                onClose = { navController.popBackStack() }
            )
        }
        composable("projets/modifier/{projetId}") { backStackEntry ->
            FormulaireProjet(
                modifier = Modifier.padding(innerPadding),
                projetId = backStackEntry.arguments?.getString("projetId"),
                onClose = { navController.popBackStack() }
            )
        }
        composable("projets/detail/{projetId}") { backStackEntry ->
            DetailProjetScreen(
                projetId = backStackEntry.arguments?.getString("projetId").orEmpty(),
                onRetour = { navController.popBackStack() },
                onVoirSalle = { salleId -> navController.navigate("salle/${Uri.encode(salleId)}") },
                onModifier = { projetId -> navController.navigate("projets/modifier/$projetId") },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}