package com.example.climbreak

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
        Log.d("Climbreak", "Instanciation")
        setContent {
            ClimbreakTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    App(Modifier.padding(innerPadding))
                }
            }
        }
    }
}


@Composable
fun App(modifier: Modifier) {
    val locationState =
        rememberLocationState(
            provider = rememberDefaultLocationProvider(),
            headingProvider = rememberDefaultHeadingProvider(),
        )

    when (val permission = locationState.permission) {
        is LocationPermission.Granted -> MyMap(locationState, modifier)
        is LocationPermission.NotGranted ->
            LocationGate(permission, onRequest = locationState::requestPermission, modifier = modifier)
        // NotDetermined : la vérification de la permission est en cours
        else -> Unit
    }
}

@Composable
fun LocationGate(
    permission: LocationPermission.NotGranted,
    onRequest: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val refused = permission.canRequest == false

    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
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
fun MyMap(locationState: LocationState, modifier: Modifier) {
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
    MaplibreMap(state = mapState, modifier = modifier)
}