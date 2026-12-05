package com.example.climbreak

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.ui.BlocVoieViewModel
import com.example.climbreak.ui.FormulaireProjet
import com.example.climbreak.ui.theme.ClimbreakTheme
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.LocationState
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.location.SystemSettingsLauncher
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.compose.location.updateCamera
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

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
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container

    // Initialise les salles en base au premier lancement (idempotent)
    LaunchedEffect(Unit) {
        container.salleRepository.initialiser()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                Destination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = {
                            navController.navigate(destination.route)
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
                MapScreen()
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

@Composable
fun MapScreen(){
    val locationState =
        rememberLocationState(
            provider = rememberDefaultLocationProvider(),
            headingProvider = rememberDefaultHeadingProvider(),
        )

    when (val permission = locationState.permission) {
        is LocationPermission.Granted -> MyMap(locationState)
        is LocationPermission.NotGranted ->
            LocationGate(permission, onRequest = locationState::requestPermission)
        // NotDetermined : la vérification de la permission est en cours
        else -> Unit
    }
}

@Composable
fun LocationGate(
    permission: LocationPermission.NotGranted,
    onRequest: () -> Unit,
) {
    val context = LocalContext.current
    val refused = permission.canRequest == false

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text =
                if (refused) {
                    // Refus définitif : la boîte de dialogue système ne se réaffichera plus
                    "La localisation a été refusée. Activez-la dans les réglages de l'application."
                } else {
                    "Climbreak a besoin de votre position pour afficher la carte."
                },
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (refused) {
                    // Ouvre la page des réglages de l'application
                    SystemSettingsLauncher(context).openApplicationSettings()
                } else {
                    // Demande la permission via la boîte de dialogue système
                    onRequest()
                }
            }
        ) {
            Text(if (refused) "Ouvrir les réglages" else "Autoriser la localisation")
        }
    }
}

@Composable
fun MyMap(locationState: LocationState) {
    val flavor = if (isSystemInDarkTheme()) "dark" else "bright"
    Log.d("MapLibre", "Choix du mode $flavor pour la carte")

    val mapState = rememberMapState(
                baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/$flavor"),
                initialCameraPosition =
                    CameraPosition(
                        center = Position(
                            latitude = 48.8566,
                            longitude = 2.3522
                        ), zoom = 12.0
                    ),
        ) { LocationIndicatorLayer(id = "user", locationState = locationState) }

    LocationTrackingEffect(locationState = locationState) {
        if (previousLocation == null) {
            mapState.animateCamera(CameraUpdate(center = currentLocation.position, zoom = 15.0))
        } else {
            updateCamera(mapState)
        }
    }

    Log.d("MapLibre", "Affichage de la carte")
    MaplibreMap(state = mapState)
}