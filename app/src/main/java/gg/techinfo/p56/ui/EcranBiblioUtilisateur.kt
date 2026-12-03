
package gg.techinfo.p56.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import gg.techinfo.p56.ui.theme.ProjetVideTheme

// Données temporaires
private data class LivreBibliotheque(
    val titre: String,
    val auteur: String,
    val statut: String
)

private val livresExemples = listOf(
    LivreBibliotheque(
        "The Love Hypothesis",
        "Ali Hazelwood",
        "En cours"
    ),
    LivreBibliotheque(
        "The Cruel Prince",
        "Holly Black",
        "À lire"
    ),
    LivreBibliotheque(
        "The Hunger Games",
        "Suzanne Collins",
        "Terminé"
    )
)

@Composable
fun EcranBiblioUtilisateur() {

    var livres by remember {
        mutableStateOf(livresExemples)
    }

    var filtre by remember {
        mutableStateOf("Tous")
    }

    val filtres = listOf(
        "Tous",
        "À lire",
        "En cours",
        "Terminé"
    )

    val livresFiltres = livres.filter {
        filtre == "Tous" || it.statut == filtre
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Ma bibliothèque",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Retrouvez toutes vos lectures.")

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            CarteStatistique(
                titre = "À lire",
                nombre = livres.count {
                    it.statut == "À lire"
                },
                modifier = Modifier.weight(1f)
            )

            CarteStatistique(
                titre = "En cours",
                nombre = livres.count {
                    it.statut == "En cours"
                },
                modifier = Modifier.weight(1f)
            )

            CarteStatistique(
                titre = "Terminés",
                nombre = livres.count {
                    it.statut == "Terminé"
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            filtres.forEach { choix ->

                if (filtre == choix) {
                    Button(
                        onClick = { filtre = choix },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text(
                            text = choix,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { filtre = choix },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text(
                            text = choix,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (livresFiltres.isEmpty()) {
            Text("Aucun livre dans cette catégorie.")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(livresFiltres) { livre ->

                CarteLivreBibliotheque(
                    livre = livre,
                    onSupprimer = {
                        livres = livres.filter {
                            it != livre
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CarteStatistique(
    titre: String,
    nombre: Int,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = nombre.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = titre,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CarteLivreBibliotheque(
    livre: LivreBibliotheque,
    onSupprimer: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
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
                    Text("PHOTO")
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = livre.titre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(livre.auteur)

                Text(
                    text = livre.statut,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            TextButton(
                onClick = onSupprimer
            ) {
                Text("Retirer")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EcranBiblioUtilisateurPreview() {
    ProjetVideTheme {
        Surface {
            EcranBiblioUtilisateur()
        }
    }
}
