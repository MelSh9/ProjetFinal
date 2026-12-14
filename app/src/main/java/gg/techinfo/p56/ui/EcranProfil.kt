package gg.techinfo.p56.ui

import android.content.Intent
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.ui.theme.ProjetVideTheme

@Composable
fun EcranProfil(
    profil: Profil?,
    profilCharge: Boolean,
    operationProfil: Boolean,
    erreurProfil: String?,
    onEnregistrer: (String, String?, List<String>) -> Unit,
    onSupprimer: () -> Unit,
    onChangerProfil: (() -> Unit)? = null,
    onDeconnexion: (() -> Unit)? = null,
    onRetour: (() -> Unit)? = null

) {

    val context = LocalContext.current

    var nom by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<String?>(null) }
    var roles by remember { mutableStateOf(listOf<String>()) }
    var confirmation by remember { mutableStateOf(false) }
    var erreurPhoto by remember { mutableStateOf<String?>(null) }

    val rolesDisponibles = listOf(
        "Lecteur",
        "Critique littéraire"
    )

    // Récupérer les informations du profil enregistré
    LaunchedEffect(profil) {
        nom = profil?.nom ?: ""
        photo = profil?.photo

        roles = profil?.roles
            ?.split(", ")
            ?.filter { it in rolesDisponibles }
            ?.take(1)
            ?: emptyList()
    }

    // Sélectionner une photo
    val selectionPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                photo = uri.toString()
                erreurPhoto = null

            } catch (e: SecurityException) {
                erreurPhoto = "Impossible de conserver cette photo."
            }
        }
    }

    if (!profilCharge) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        if (onRetour != null) {
            TextButton(
                onClick = onRetour,
                enabled = !operationProfil
            ) {
                Text("← Retour")
            }
        }

        Text(
            text = if (profil == null) {
                "Créer un profil"
            } else {
                "Mon profil"
            },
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
                        modifier = Modifier.fillMaxSize(),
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
                    selectionPhoto.launch(arrayOf("image/*"))
                },
                enabled = !operationProfil
            ) {
                Text("Choisir une photo")
            }

            erreurPhoto?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !operationProfil,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "Rôle",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        rolesDisponibles.forEach { role ->

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = roles.contains(role),
                    enabled = !operationProfil,
                    onClick = {
                        roles = listOf(role)
                    }
                )

                Text(role)
            }
        }


        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                onEnregistrer(nom, photo, roles)
            },
            enabled = nom.isNotBlank() &&
                    roles.size == 1 &&
                    !operationProfil,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (profil == null) {
                    "Créer le profil"
                } else {
                    "Modifier le profil"
                }
            )
        }


        if (profil != null) {
            OutlinedButton(
                onClick = {
                    confirmation = true
                },
                enabled = !operationProfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Supprimer le profil")
            }
        }

        if (profil != null) {

            if (onChangerProfil != null) {
                OutlinedButton(
                    onClick = onChangerProfil,
                    enabled = !operationProfil,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Changer de profil")
                }
            }

            if (onDeconnexion != null) {
                OutlinedButton(
                    onClick = onDeconnexion,
                    enabled = !operationProfil,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Se déconnecter")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        if (operationProfil) {
            CircularProgressIndicator()
        }

        erreurProfil?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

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

                    Text("Rôles : ${profilEnregistre.roles}")
                }
            }
        }
    }

    if (confirmation) {

        AlertDialog(
            onDismissRequest = {
                confirmation = false
            },

            title = {
                Text("Supprimer le profil?")
            },

            text = {
                Text("Voulez-vous vraiment supprimer votre profil?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        confirmation = false
                        onSupprimer()
                    }
                ) {
                    Text("Supprimer")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        confirmation = false
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EcranProfilPreview() {
    ProjetVideTheme {
        Surface {
            EcranProfil(
                profil = null,
                profilCharge = true,
                operationProfil = false,
                erreurProfil = null,
                onEnregistrer = { _, _, _ -> },
                onSupprimer = {}
            )
        }
    }
}
