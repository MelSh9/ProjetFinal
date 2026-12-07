package gg.techinfo.p56.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.ui.theme.ProjetVideTheme

@Composable
fun EcranSelectionProfil(
    profils: List<Profil>,
    profilCharge: Boolean,
    onProfilChoisi: (Int) -> Unit,
    onCreerProfil: () -> Unit,
    onInvite: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Mon salon de livres",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Qui lit aujourd'hui?",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Choisissez votre profil.")

        Spacer(modifier = Modifier.height(32.dp))

        if (!profilCharge) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.weight(1f))

        } else {

            if (profils.isEmpty()) {
                Text("Aucun profil enregistré.")
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement =
                    Arrangement.spacedBy(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(24.dp)
            ) {

                items(
                    items = profils,
                    key = { it.id }
                ) { profil ->

                    CarteProfil(
                        profil = profil,
                        onClick = {
                            onProfilChoisi(profil.id)
                        }
                    )
                }

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCreerProfil() },
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Surface(
                            modifier = Modifier.size(90.dp),
                            shape = CircleShape,
                            color = MaterialTheme
                                .colorScheme.surfaceVariant
                        ) {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = "+",
                                    style = MaterialTheme
                                        .typography.headlineLarge,
                                    color = MaterialTheme
                                        .colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Ajouter un profil")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onInvite,
            enabled = profilCharge,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Continuer en tant qu'invité")
        }
    }
}

@Composable
private fun CarteProfil(
    profil: Profil,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Surface(
            modifier = Modifier.size(90.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondary
        ) {

            if (profil.photo != null) {

                AsyncImage(
                    model = profil.photo,
                    contentDescription = profil.nom,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

            } else {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = profil.nom.take(1).uppercase(),
                        style = MaterialTheme
                            .typography.headlineLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = profil.nom,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = profil.roles,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EcranSelectionProfilPreview() {

    ProjetVideTheme {

        Surface {

            EcranSelectionProfil(
                profils = listOf(
                    Profil(
                        id = 1,
                        nom = "Emma",
                        photo = null,
                        roles = "Lecteur"
                    ),
                    Profil(
                        id = 2,
                        nom = "Sarah",
                        photo = null,
                        roles = "Auteur"
                    )
                ),
                profilCharge = true,
                onProfilChoisi = {},
                onCreerProfil = {},
                onInvite = {}
            )
        }
    }
}
