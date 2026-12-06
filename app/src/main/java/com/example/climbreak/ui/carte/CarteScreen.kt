package com.example.climbreak.ui.carte

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.SystemSettingsLauncher
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState

@Composable
fun CarteScreen(
    onSalleClick: (salleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = (context.applicationContext as ClimbreakApplication).container
    val viewModel: CarteViewModel = viewModel(
        factory = CarteViewModel.factory(container.salleRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        headingProvider = rememberDefaultHeadingProvider(),
    )
    val permission = locationState.permission

    Box(modifier = modifier.fillMaxSize()) {
        when (val state = uiState) {
            CarteUiState.Chargement ->
                CircularProgressIndicator(Modifier.align(Alignment.Center))

            is CarteUiState.Erreur ->
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(state.message, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = viewModel::charger) { Text("Réessayer") }
                }

            CarteUiState.Vide ->
                Text("Aucune salle à afficher.", Modifier.align(Alignment.Center))

            is CarteUiState.Succes ->
                SallesMap(
                    salles = state.salles,
                    onSalleClick = onSalleClick,
                    locationState = locationState.takeIf { permission is LocationPermission.Granted },
                )
        }

        if (permission is LocationPermission.NotGranted) {
            Button(
                onClick = {
                    if (permission.canRequest == false) {
                        SystemSettingsLauncher(context).openApplicationSettings()
                    } else {
                        locationState.requestPermission()
                    }
                },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            ) {
                Text("Ma position")
            }
        }
    }
}