package com.example.climbreak.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.climbreak.R
import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.formatHeure
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.nomDuJour
import com.example.climbreak.data.texteEtat


private val VertOuvert = Color(0xFF1A6B4A)
private val RougeFerme = Color(0xFFC62828)

@DrawableRes
fun imageDeSalle(imageName: String): Int = when (imageName) {
    else -> R.drawable.salle_generique
}

@Composable
fun EtatLigne(etat: EtatOuverture, jourActuel: Int) {
    val (libelle, couleur) = when (etat) {
        is EtatOuverture.Ouvert -> stringResource(R.string.etat_ouvert) to VertOuvert
        is EtatOuverture.Ferme -> stringResource(R.string.etat_ferme) to RougeFerme
        EtatOuverture.Inconnu -> return
    }
    Row {
        Text(libelle, color = couleur, fontWeight = FontWeight.Bold)
        Text(" · " + texteEtat(etat, jourActuel))
    }
}

@Composable
fun Pastille(texte: String) {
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
fun LigneAdresse(salle: Salle) {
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
}

@Composable
fun TableauHoraires(horaires: List<Horaire>, jourActuel: Int) {
    for (jour in 1..7) {
        val plages = horaires.filter { it.jour == jour }.sortedBy { it.ouverture }
        val texte = if (plages.isEmpty()) stringResource(R.string.etat_ferme)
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

@Composable
fun BoutonSuivre(suivie: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (suivie) {
        FilledTonalButton(onClick = onClick, modifier = modifier) {
            Icon(Icons.Default.Favorite, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.salle_suivie))
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) {
            Icon(Icons.Default.FavoriteBorder, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.salle_suivre))
        }
    }
}
