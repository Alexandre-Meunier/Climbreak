package com.example.climbreak

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.ui.BlocVoieViewModel
import com.example.climbreak.ui.FormulaireProjet
import com.example.climbreak.ui.carte.CarteScreen
import com.example.climbreak.ui.detail.DetailSalleScreen
import com.example.climbreak.ui.messalles.MesSallesScreen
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
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                Destination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            selectedDestination = index
                        },
                        icon = {
                            Icon(painterResource(destination.icon), contentDescription = destination.contentDescription)
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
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
                        navController.navigate("projet/ajouter") { launchSingleTop = true }
                    }
                )
            }
            composable("projet/ajouter") {
                FormulaireProjet(
                    modifier = Modifier.padding(innerPadding),
                    onClose = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun ProjectListScreen(modifier: Modifier, onAjouter: () -> Unit) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: BlocVoieViewModel = viewModel(
        factory = BlocVoieViewModel.factory(container.blocVoieRepository, container.salleRepository)
    )
    val blocsVoies by viewModel.blocsVoies.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(8.dp)) {
        Text("Liste des projets", style = MaterialTheme.typography.titleLarge)

        Text("${blocsVoies.count()} projets trouvés")

        Button(
            onClick = onAjouter,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Ajouter un projet")
        }

        if (blocsVoies.isEmpty()) {
            Text(
                text = "Aucun projet pour le moment.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(blocsVoies, key = { it.id }) { blocVoie ->
                    BlocVoieCard(
                        blocVoie = blocVoie,
                        onDelete = { viewModel.supprimer(blocVoie) }
                    )
                }
            }
        }
    }
}

@Composable
fun BlocVoieCard(blocVoie: BlocVoie, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(blocVoie.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${blocVoie.type.name.lowercase().replaceFirstChar { it.uppercase() }} · ${blocVoie.cotation}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer")
            }
        }
    }
}