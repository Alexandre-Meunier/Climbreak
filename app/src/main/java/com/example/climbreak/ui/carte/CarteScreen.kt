package com.example.climbreak.ui.carte

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import com.example.climbreak.R
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.SystemSettingsLauncher
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState

@Composable
fun CarteScreen(
    onVoirSalle: (salleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = (context.applicationContext as ClimbreakApplication).container
    val viewModel: CarteViewModel = viewModel(
        factory = CarteViewModel.factory(container.salleRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selection by viewModel.selection.collectAsStateWithLifecycle()
    var derniereSelection by remember { mutableStateOf(selection) }
    if (selection != null) derniereSelection = selection

    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        headingProvider = rememberDefaultHeadingProvider(),
    )
    val permission = locationState.permission

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
        )

        Box(Modifier.fillMaxSize()) {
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
                        Button(onClick = viewModel::charger) { Text(stringResource(R.string.retry)) }
                    }

                CarteUiState.Vide ->
                    Text(stringResource(R.string.carte_aucune_salle), Modifier.align(Alignment.Center))

                is CarteUiState.Succes ->
                    SallesMap(
                        salles = state.salles,
                        selectionId = selection?.salle?.id,
                        onSalleClick = viewModel::selectionnerSalle,
                        locationState = locationState.takeIf { permission is LocationPermission.Granted },
                    )
            }

            if (permission is LocationPermission.NotGranted && selection == null) {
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
                    Text(stringResource(R.string.carte_ma_position))
                }
            }

            PanneauSelection(
                visible = selection != null,
                selection = derniereSelection,
                onFermer = viewModel::fermerSelection,
                onBasculerSuivi = viewModel::basculerSuivi,
                onVoirSalle = onVoirSalle,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun PanneauSelection(
    visible: Boolean,
    selection: SalleSelectionnee?,
    onFermer: () -> Unit,
    onBasculerSuivi: () -> Unit,
    onVoirSalle: (salleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { hauteur -> hauteur },
        exit = slideOutVertically { hauteur -> hauteur },
        modifier = modifier,
    ) {
        selection?.let {
            SallePanneau(
                selection = it,
                onFermer = onFermer,
                onBasculerSuivi = onBasculerSuivi,
                onVoirSalle = onVoirSalle,
            )
        }
    }
}
