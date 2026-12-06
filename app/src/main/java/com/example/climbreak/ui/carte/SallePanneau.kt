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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.formatHeure
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.nomDuJour
import com.example.climbreak.data.texteEtat

private val VertOuvert = Color(0xFF1A6B4A)
private val RougeFerme = Color(0xFFC62828)

@Composable
fun SallePanneau(
    selection: SalleSelectionnee,
    onFermer: () -> Unit,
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
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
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
                EtatLigne(selection)

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (salle.bouldering) Pastille("Bloc")
                    if (salle.routes) Pastille("Voies")
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        uriHandler.openUri(
                            "https://www.google.com/maps/dir/?api=1&destination=${salle.latitude},${salle.longitude}"
                        )
                    }) { Text("Itinéraire") }
                    OutlinedButton(onClick = { uriHandler.openUri(salle.website) }) { Text("Site web") }
                    OutlinedButton(onClick = { onVoirSalle(salle.id) }) { Text("Détails") }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(salle.address, style = MaterialTheme.typography.bodyLarge)
                        Text("${salle.postcode} ${salle.city}", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Horaires", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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

@Composable
private fun EtatLigne(selection: SalleSelectionnee) {
    val (libelle, couleur) = when (selection.etat) {
        is EtatOuverture.Ouvert -> "Ouvert" to VertOuvert
        is EtatOuverture.Ferme -> "Fermé" to RougeFerme
        EtatOuverture.Inconnu -> return
    }
    Row {
        Text(libelle, color = couleur, fontWeight = FontWeight.Bold)
        Text(" · " + texteEtat(selection.etat, selection.jourActuel))
    }
}

@Composable
private fun Pastille(texte: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            texte,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun TableauHoraires(horaires: List<Horaire>, jourActuel: Int) {
    for (jour in 1..7) {
        val plages = horaires.filter { it.jour == jour }.sortedBy { it.ouverture }
        val texte = if (plages.isEmpty()) "Fermé"
        else plages.joinToString { "${formatHeure(it.ouverture)} – ${formatHeure(it.fermeture)}" }
        val poids = if (jour == jourActuel) FontWeight.Bold else FontWeight.Normal
        Row(Modifier.padding(vertical = 2.dp)) {
            Text(
                nomDuJour(jour).replaceFirstChar { it.uppercase() },
                fontWeight = poids,
                modifier = Modifier.width(110.dp),
            )
            Text(texte, fontWeight = poids)
        }
    }
}
