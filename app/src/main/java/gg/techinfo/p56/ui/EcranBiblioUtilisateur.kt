package gg.techinfo.p56.ui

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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.R
import gg.techinfo.p56.data.LivreSauvegarde
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import androidx.compose.foundation.clickable

@Composable
fun EcranBiblioUtilisateur(
    livres: List<LivreSauvegarde>,
    onRetirer: (String) -> Unit,
    onModifierStatut: (String, String) -> Unit,
    onLivreChoisi: (LivreSauvegarde) -> Unit = {},
    peutCritiquer: Boolean = false,
    onModifierCritique: (String, String?) -> Unit = { _, _ -> }
) {

    var filtre by rememberSaveable {
        mutableStateOf("Tous")
    }

    val filtres = listOf(
        "Tous",
        "À lire",
        "En cours",
        "Terminé"
    )

    val livresFiltres = if (filtre == "Tous") {
        livres
    } else {
        livres.filter { it.statut == filtre }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = stringResource(R.string.ma_biblioth_que),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(stringResource(R.string.retrouvez_toutes_vos_lectures))

        Spacer(modifier = Modifier.height(20.dp))

        // Statistiques de lecture
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            CarteStatistique(
                nombre = livres.count { it.statut == "À lire" },
                titre = stringResource(R.string.A_lire),
                modifier = Modifier.weight(1f)
            )

            CarteStatistique(
                nombre = livres.count { it.statut == "En cours" },
                titre = stringResource(R.string.en_cours),
                modifier = Modifier.weight(1f)
            )

            CarteStatistique(
                nombre = livres.count { it.statut == "Terminé" },
                titre = stringResource(R.string.termin_s),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Filtres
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

        // Bibliothèque vide
        if (livresFiltres.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = if (livres.isEmpty()) {
                        stringResource(R.string.votre_biblioth_que_est_vide)
                    } else {
                        stringResource(R.string.aucun_livre_dans_cette_cat_gorie)
                    },
                    color = MaterialTheme.colorScheme.primary
                )
            }

        } else {

            // Livres sauvegardés
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = livresFiltres,
                    key = { it.idLivre }
                ) { livre ->



                    CarteLivreBibliotheque(
                        livre = livre,

                        onRetirer = {
                            onRetirer(livre.idLivre)
                        },

                        onModifierStatut = { statut ->
                            onModifierStatut(livre.idLivre, statut)
                        },

                        onLivreChoisi = {
                            onLivreChoisi(livre)
                        },

                        peutCritiquer = peutCritiquer,

                        onModifierCritique = { critique ->
                            onModifierCritique(livre.idLivre, critique)
                        }
                    )

                }
            }
        }
    }
}

@Composable
private fun CarteStatistique(
    nombre: Int,
    titre: String,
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
    livre: LivreSauvegarde,
    onRetirer: () -> Unit,
    onModifierStatut: (String) -> Unit,
    onLivreChoisi: () -> Unit,
    peutCritiquer: Boolean,
    onModifierCritique: (String?) -> Unit
) {

    var menuOuvert by remember {
        mutableStateOf(false)
    }

    val statuts = listOf(
        "À lire",
        "En cours",
        "Terminé"
    )
    var afficherCritique by rememberSaveable(
        livre.profilId,
        livre.idLivre
    ) {
        mutableStateOf(false)
    }

    var texteCritique by rememberSaveable(
        livre.profilId,
        livre.idLivre
    ) {
        mutableStateOf(livre.critique ?: "")
    }


    if (afficherCritique && peutCritiquer) {

        AlertDialog(

            onDismissRequest = {
                afficherCritique = false
            },

            title = {
                Text(
                    if (livre.critique.isNullOrBlank()) {
                        "Écrire une critique"
                    } else {
                        "Modifier ma critique"
                    }
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = livre.titre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = texteCritique,
                        onValueChange = {
                            texteCritique = it
                        },
                        label = {
                            Text("Ma critique")
                        },
                        placeholder = {
                            Text("Qu'avez-vous pensé de ce livre ?")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8
                    )

                    if (!livre.critique.isNullOrBlank()) {

                        TextButton(
                            onClick = {
                                onModifierCritique(null)
                                afficherCritique = false
                            }
                        ) {
                            Text(
                                text = "Supprimer la critique",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    enabled = texteCritique.isNotBlank(),
                    onClick = {
                        onModifierCritique(texteCritique)
                        afficherCritique = false
                    }
                ) {
                    Text("Enregistrer")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        afficherCritique = false
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }



    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            // Informations du livre
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onLivreChoisi() },
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        modifier = Modifier.size(
                            width = 65.dp,
                            height = 95.dp
                        ),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondary
                    ) {

                        if (livre.couverture != null) {

                            AsyncImage(
                                model = "https://covers.openlibrary.org/b/id/${livre.couverture}-M.jpg",
                                contentDescription = livre.titre,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )

                        } else {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    stringResource(R.string.photo),
                                    fontSize = 12.sp
                                )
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
                            text = livre.auteur,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        livre.annee?.let {
                            Text(
                                text = "Publié en $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = livre.statut,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Bouton de critique
                if (peutCritiquer) {
                    TextButton(
                        onClick = {
                            texteCritique = livre.critique ?: ""
                            afficherCritique = true
                        },
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Critique", fontSize = 12.sp)
                    }
                }
            }

            // Affichage de la critique
            if (peutCritiquer && !livre.critique.isNullOrBlank()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ma critique",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = livre.critique,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Statut et suppression du livre
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box {

                    TextButton(
                        onClick = { menuOuvert = true }
                    ) {
                        Text("${livre.statut} ▼")
                    }

                    DropdownMenu(
                        expanded = menuOuvert,
                        onDismissRequest = {
                            menuOuvert = false
                        }
                    ) {

                        statuts.forEach { statut ->

                            DropdownMenuItem(
                                text = { Text(statut) },
                                onClick = {
                                    onModifierStatut(statut)
                                    menuOuvert = false
                                }
                            )
                        }
                    }
                }

                TextButton(onClick = onRetirer) {
                    Text("Retirer")
                }
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun EcranBiblioUtilisateurPreview() {

    ProjetVideTheme {

        Surface {

            EcranBiblioUtilisateur(
                livres = emptyList(),
                onRetirer = {},
                onModifierStatut = { _, _ -> }
            )
        }
    }
}
