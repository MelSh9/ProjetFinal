
package gg.techinfo.p56.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.ui.theme.ProjetVideTheme

@Composable
fun EcranDetails(
    titre: String,
    auteur: String,
    annee: Int,
    description: String,
    couverture: Int? = null,
    onRetour: () -> Unit,
    onAjouter: (String) -> Unit,
    profilActif: Boolean = false,
    onSelectionProfil: () -> Unit = {},
    statutInitial: String = "À lire"

) {

    var statut by remember(titre, statutInitial) {
        mutableStateOf(statutInitial)
    }

    var menuOuvert by remember { mutableStateOf(false) }

    val statuts = listOf(
        "À lire",
        "En cours",
        "Terminé"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        TextButton(onClick = onRetour) {
            Text("← Retour")
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Surface(
                modifier = Modifier.size(
                    width = 140.dp,
                    height = 200.dp
                ),
                color = MaterialTheme.colorScheme.secondary,
                shape = MaterialTheme.shapes.medium
            ) {
                if (couverture != null) {
                    AsyncImage(
                        model = "https://covers.openlibrary.org/b/id/$couverture-L.jpg",
                        contentDescription = titre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PHOTO")
                    }
                }
            }


            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = titre,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = auteur,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Publié en $annee",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Divider()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "À propos du livre",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))


        if (profilActif) {

            Text(
                text = "Statut de lecture",
                style = MaterialTheme.typography.titleMedium
            )

            Box {

                OutlinedButton(
                    onClick = { menuOuvert = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("$statut ▼")
                }

                DropdownMenu(
                    expanded = menuOuvert,
                    onDismissRequest = { menuOuvert = false }
                ) {
                    statuts.forEach { choix ->

                        DropdownMenuItem(
                            text = { Text(choix) },
                            onClick = {
                                statut = choix
                                menuOuvert = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onAjouter(statut) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ajouter à ma bibliothèque")
            }

        } else {

            Text(
                text = "Profil requis",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Vous devez créer ou sélectionner un profil pour ajouter ce livre à votre bibliothèque."
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSelectionProfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sélectionner un profil")
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun EcranDetailsPreview() {
    ProjetVideTheme {
        Surface {
            EcranDetails(
                titre = "The Love Hypothesis",
                auteur = "Ali Hazelwood",
                annee = 2021,
                description = "Une étudiante en sciences se retrouve dans une fausse relation.",
                onRetour = {},
                onAjouter = {}
            )
        }
    }
}
