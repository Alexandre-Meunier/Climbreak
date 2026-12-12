package com.example.climbreak.ui.projet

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.ui.components.Pastille

@Composable
fun DetailProjetScreen(
    projetId: String,
    onRetour: () -> Unit,
    onVoirSalle: (salleId: String) -> Unit,
    onModifier: (projetId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: DetailProjetViewModel = viewModel(
        factory = DetailProjetViewModel.factory(projetId, container.blocVoieRepository, container.salleRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is DetailProjetUiState.Supprime) onRetour()
    }

    Column(modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onRetour) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.retour))
            }
            Text(stringResource(R.string.projet_titre), style = MaterialTheme.typography.titleMedium)
        }

        Box(Modifier.fillMaxSize()) {
            when (val state = uiState) {
                DetailProjetUiState.Chargement, DetailProjetUiState.Supprime ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is DetailProjetUiState.Erreur ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(state.message, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = viewModel::charger) { Text(stringResource(R.string.retry)) }
                    }

                is DetailProjetUiState.Succes ->
                    DetailProjetContenu(
                        state = state,
                        onVoirSalle = onVoirSalle,
                        onModifier = onModifier,
                        onEnregistrerNotes = viewModel::enregistrerNotes,
                        onSupprimer = viewModel::supprimer,
                    )
            }
        }
    }
}

@Composable
private fun DetailProjetContenu(
    state: DetailProjetUiState.Succes,
    onVoirSalle: (salleId: String) -> Unit,
    onModifier: (projetId: String) -> Unit,
    onEnregistrerNotes: (String) -> Unit,
    onSupprimer: () -> Unit,
) {
    val projet = state.projet
    val salle = state.salle
    var notes by rememberSaveable(projet.id) { mutableStateOf(projet.notes) }
    var confirmationOuverte by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(projet.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pastille(if (projet.type == TypeBlocVoie.BLOC) stringResource(R.string.pastille_bloc) else stringResource(R.string.pastille_voies))
            Pastille(projet.cotation)
        }

        Card(
            Modifier
                .fillMaxWidth()
                .clickable { onVoirSalle(salle.id) }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Default.Place, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(salle.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${salle.brand} · ${salle.district}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.voir_la_salle))
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(140.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.photo_bientot), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text(stringResource(R.string.notes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            placeholder = { Text(stringResource(R.string.notes_placeholder)) },
            minLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { onEnregistrerNotes(notes) },
            enabled = notes != projet.notes,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (notes == projet.notes) stringResource(R.string.notes_enregistrees)
                else stringResource(R.string.enregistrer_les_notes)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onModifier(projet.id) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.modifier))
            }
            OutlinedButton(
                onClick = { confirmationOuverte = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.supprimer))
            }
        }
    }

    if (confirmationOuverte) {
        AlertDialog(
            onDismissRequest = { confirmationOuverte = false },
            title = { Text(stringResource(R.string.suppression_titre)) },
            text = { Text(stringResource(R.string.suppression_message, projet.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmationOuverte = false
                        onSupprimer()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.supprimer)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmationOuverte = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
