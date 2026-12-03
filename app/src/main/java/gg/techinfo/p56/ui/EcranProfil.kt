
package gg.techinfo.p56.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.ui.theme.ProjetVideTheme

// Profil temporaire
private data class ProfilExemple(
    val nom: String,
    val photo: String?,
    val roles: List<String>
)

@Composable
fun EcranProfil() {

    var nom by remember { mutableStateOf("") }

    var photo by remember {
        mutableStateOf<String?>(null)
    }

    var roles by remember {
        mutableStateOf(listOf<String>())
    }

    var profil by remember {
        mutableStateOf<ProfilExemple?>(null)
    }

    val rolesDisponibles = listOf(
        "Lecteur",
        "Auteur",
        "Critique littéraire"
    )

    val selectionPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photo = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "Mon profil",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Personnalisez votre espace de lecture.")

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Surface(
                modifier = Modifier.size(110.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary
            ) {

                if (photo != null) {

                    AsyncImage(
                        model = photo,
                        contentDescription = "Photo de profil",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PHOTO")
                    }
                }
            }

            TextButton(
                onClick = {
                    selectionPhoto.launch("image/*")
                }
            ) {
                Text("Choisir une photo")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Rôles",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        rolesDisponibles.forEach { role ->

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = roles.contains(role),
                    onCheckedChange = { selectionne ->

                        roles = if (selectionne) {
                            roles + role
                        } else {
                            roles - role
                        }
                    }
                )

                Text(role)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                profil = ProfilExemple(
                    nom = nom.trim(),
                    photo = photo,
                    roles = roles
                )
            },
            enabled = nom.isNotBlank() &&
                    roles.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enregistrer le profil")
        }

        OutlinedButton(
            onClick = {
                profil = null
                nom = ""
                photo = null
                roles = emptyList()
            },
            enabled = profil != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Supprimer le profil")
        }

        Spacer(modifier = Modifier.height(16.dp))

        profil?.let { profilEnregistre ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Profil enregistré",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text("Nom : ${profilEnregistre.nom}")

                    Text(
                        "Rôles : ${profilEnregistre.roles.joinToString(", ")}"
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EcranProfilPreview() {
    ProjetVideTheme {
        Surface {
            EcranProfil()
        }
    }
}
