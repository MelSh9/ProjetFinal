
package gg.techinfo.p56.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.R
import gg.techinfo.p56.data.Livre
import gg.techinfo.p56.ui.theme.ProjetVideTheme

@Composable
fun EcranAccueil(
    livres: List<Livre>,
    chargement: Boolean,
    erreur: String?,
    onRecherche: (String) -> Unit,
    onLivreChoisi: (Livre) -> Unit
) {

    var recherche by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = stringResource(R.string.mon_salon_de_livres),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(stringResource(R.string.d_couvrez_votre_prochaine_lecture))

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = recherche,
            onValueChange = { recherche = it },
            label = { Text(stringResource(R.string.rechercher_un_livre)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onRecherche(recherche) },
            enabled = recherche.isNotBlank() && !chargement,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.rechercher))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.d_couvrir_les_livres),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (chargement) {

            CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )

        } else if (erreur != null) {

            Text(
                text = erreur,
                color = MaterialTheme.colorScheme.error
            )

        } else if (livres.isEmpty()) {

            Text(stringResource(R.string.aucun_livre_afficher_lancez_une_recherche))

        } else {

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(livres) { livre ->

                    CarteLivre(
                        livre = livre,
                        onClick = {
                            onLivreChoisi(livre)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarteLivre(
    livre: Livre,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (livre.couverture != null) {

                AsyncImage(
                    model = "https://covers.openlibrary.org/b/id/${livre.couverture}-M.jpg",
                    contentDescription = livre.titre,
                    modifier = Modifier.size(
                        width = 65.dp,
                        height = 95.dp
                    ),
                    contentScale = ContentScale.Fit
                )

            } else {

                Surface(
                    modifier = Modifier.size(
                        width = 65.dp,
                        height = 95.dp
                    ),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.photo))
                    }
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

                Text(
                    text = livre.auteurs?.joinToString(", ")
                        ?: stringResource(R.string.auteur_inconnu)
                )

                Text(
                    text = livre.annee?.toString()
                        ?: stringResource(R.string.ann_e_inconnue),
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
            EcranAccueil(
                livres = emptyList(),
                chargement = false,
                erreur = null,
                onRecherche = {},
                onLivreChoisi = {}
            )
        }
    }
}
