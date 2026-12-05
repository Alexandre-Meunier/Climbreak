package com.example.climbreak

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.climbreak.ui.theme.ClimbreakTheme
import org.maplibre.compose.camera.CameraPosition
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
                    MyMap(Modifier.padding(innerPadding))
                }
            }
        }
    }
}


@Composable
fun MyMap(modifier: Modifier) {
    val flavor = if (isSystemInDarkTheme()) "dark" else "bright"
    Log.d("MapLibre", "Choix du mode $flavor pour la carte")

    val mapState =
        rememberMapState(
            baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/$flavor"),
            initialCameraPosition =
                CameraPosition(
                    center = Position(
                        latitude = 48.8566,
                        longitude = 2.3522
                    ), zoom = 12.0
                ),
        )

    Log.d("MapLibre", "Affichage de la carte")
    MaplibreMap(state = mapState, modifier = modifier)
}