package com.example.climbreak.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import com.example.climbreak.R
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.ui.components.BoutonSuivre
import com.example.climbreak.ui.components.EtatLigne
import com.example.climbreak.ui.components.LigneAdresse
import com.example.climbreak.ui.components.Pastille
import com.example.climbreak.ui.components.TableauHoraires
import com.example.climbreak.ui.components.imageDeSalle

@Composable
fun DetailSalleScreen(
    salleId: String,
    onRetour: () -> Unit,
    onVoirProjet: (projetId: String) -> Unit,
    onAjouterProjet: (salleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: DetailSalleViewModel = viewModel(
        factory = DetailSalleViewModel.factory(salleId, container.salleRepository, container.blocVoieRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onRetour) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.retour))
            }
            Text(stringResource(R.string.detail_salle_titre), style = MaterialTheme.typography.titleMedium)
        }

        Box(Modifier.fillMaxSize()) {
            when (val state = uiState) {
                DetailSalleUiState.Chargement ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is DetailSalleUiState.Erreur ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(state.message, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = viewModel::charger) { Text(stringResource(R.string.retry)) }
                    }

                is DetailSalleUiState.Succes ->
                    DetailSalleContenu(
                        state = state,
                        onBasculerSuivi = viewModel::basculerSuivi,
                        onVoirProjet = onVoirProjet,
                        onAjouterProjet = onAjouterProjet,
                    )
            }
        }
    }
}

@Composable
private fun DetailSalleContenu(
    state: DetailSalleUiState.Succes,
    onBasculerSuivi: () -> Unit,
    onVoirProjet: (projetId: String) -> Unit,
    onAjouterProjet: (salleId: String) -> Unit,
) {
    val salle = state.salle
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Image(
                painter = painterResource(imageDeSalle(salle.imageName)),
                contentDescription = stringResource(R.string.image_salle, salle.name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(salle.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${salle.brand} · ${salle.district}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                EtatLigne(state.etat, state.jourActuel)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (salle.bouldering) Pastille(stringResource(R.string.pastille_bloc))
                    if (salle.routes) Pastille(stringResource(R.string.pastille_voies))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoutonSuivre(suivie = salle.suivie, onClick = onBasculerSuivi)
                    OutlinedButton(onClick = { uriHandler.openUri(salle.website) }) { Text(stringResource(R.string.site_web)) }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                LigneAdresse(salle)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.horaires), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                if (state.horaires.isEmpty()) Text(salle.openingHours)
                else TableauHoraires(state.horaires, state.jourActuel)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.mes_projets_ici),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onAjouterProjet(salle.id) }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.ajouter))
                    }
                }
            }
        }

        // État "vide" de l'écran Détail : la salle n'a encore aucun projet.
        if (state.blocsVoies.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.detail_vide),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            items(state.blocsVoies, key = { it.id }) { blocVoie ->
                ProjetLigne(
                    blocVoie = blocVoie,
                    onClick = { onVoirProjet(blocVoie.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ProjetLigne(blocVoie: BlocVoie, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(blocVoie.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                (if (blocVoie.type == TypeBlocVoie.BLOC) stringResource(R.string.pastille_bloc) else stringResource(R.string.pastille_voies)) + " · " + blocVoie.cotation,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
