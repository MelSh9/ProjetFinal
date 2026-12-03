package gg.techinfo.p56.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import gg.techinfo.p56.ui.theme.ProjetVideTheme

// Données temporaires
private data class LivreExemple(
    val titre: String,
    val auteur: String,
    val annee: Int
)

private val livresExemples = listOf(
    LivreExemple("The Love Hypothesis", "Ali Hazelwood", 2021),
    LivreExemple("The Hunger Games", "Suzanne Collins", 2008),
    LivreExemple(
        "The Seven Husbands of Evelyn Hugo",
        "Taylor Jenkins Reid",
        2017
    ),
    LivreExemple("The Cruel Prince", "Holly Black", 2018)
)

@Composable
fun EcranAccueil() {

    var recherche by remember { mutableStateOf("") }

    val livresFiltres = livresExemples.filter {
        it.titre.contains(recherche, ignoreCase = true) ||
                it.auteur.contains(recherche, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Salon littéraire",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Découvrez votre prochaine lecture.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = recherche,
            onValueChange = { recherche = it },
            label = { Text("Rechercher un livre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Découvrir les livres",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (livresFiltres.isEmpty()) {
            Text("Aucun livre trouvé.")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(livresFiltres) { livre ->
                CarteLivre(livre)
            }
        }
    }
}

@Composable
private fun CarteLivre(livre: LivreExemple) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(
                    width = 55.dp,
                    height = 80.dp
                ),
                color = MaterialTheme.colorScheme.secondary,
                shape = MaterialTheme.shapes.small
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text("📖")
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = livre.titre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = livre.auteur,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = livre.annee.toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EcranAccueilPreview() {
    ProjetVideTheme {
        Surface {
            EcranAccueil()
        }
    }
}
