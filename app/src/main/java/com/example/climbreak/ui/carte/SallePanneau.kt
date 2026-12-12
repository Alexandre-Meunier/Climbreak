package com.example.climbreak.ui.carte

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.climbreak.R
import com.example.climbreak.ui.components.BoutonSuivre
import com.example.climbreak.ui.components.EtatLigne
import com.example.climbreak.ui.components.LigneAdresse
import com.example.climbreak.ui.components.Pastille
import com.example.climbreak.ui.components.TableauHoraires

@Composable
fun SallePanneau(
    selection: SalleSelectionnee,
    onFermer: () -> Unit,
    onBasculerSuivi: () -> Unit,
    onVoirSalle: (salleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val salle = selection.salle
    val uriHandler = LocalUriHandler.current

    BackHandler(onBack = onFermer)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.45f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 2.dp,
        shadowElevation = 12.dp,
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Column(
                Modifier.pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount -> if (dragAmount > 20) onFermer() }
                }
            ) {
                Box(
                    Modifier
                        .padding(top = 10.dp, bottom = 6.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp))
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        salle.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onFermer) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.fermer))
                    }
                }
                Text(
                    "${salle.brand} · ${salle.district}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(Modifier.verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(6.dp))
                EtatLigne(selection.etat, selection.jourActuel)

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (salle.bouldering) Pastille(stringResource(R.string.pastille_bloc))
                    if (salle.routes) Pastille(stringResource(R.string.pastille_voies))
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    Button(onClick = {
                        uriHandler.openUri(
                            "https://www.google.com/maps/dir/?api=1&destination=${salle.latitude},${salle.longitude}"
                        )
                    }) { Text(stringResource(R.string.itineraire)) }
                    BoutonSuivre(suivie = salle.suivie, onClick = onBasculerSuivi)
                    OutlinedButton(onClick = { onVoirSalle(salle.id) }) { Text(stringResource(R.string.details)) }
                    OutlinedButton(onClick = { uriHandler.openUri(salle.website) }) { Text(stringResource(R.string.site_web)) }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(Modifier.height(14.dp))

                LigneAdresse(salle)

                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.horaires), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                if (selection.horaires.isEmpty()) {
                    Text(salle.openingHours, style = MaterialTheme.typography.bodyMedium)
                } else {
                    TableauHoraires(selection.horaires, selection.jourActuel)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
