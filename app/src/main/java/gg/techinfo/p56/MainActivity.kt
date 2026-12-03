
/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://apache.org
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package gg.techinfo.p56

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase.getDatabase(this)
        val profilDao = db.userDao()

        var isDataReady by mutableStateOf(false)

        CoroutineScope(Dispatchers.IO).launch {
            if (profilDao.getAllUsers().isEmpty()) {
                // 1. Encodage de Monsieur Patate
                val mp = BitmapFactory.decodeResource(resources, R.drawable.mp)
                val mpbase64 = encodeJpegToBase64(bitmap = mp)

                // 2. Encodage de Madame Patate
                val madame = BitmapFactory.decodeResource(resources, R.drawable.madamepatate)
                val madamebase64 = encodeJpegToBase64(bitmap = madame)

                // 3. Insertion dans Room
                profilDao.insertProfil(Profil(nom = "Monsieur Patate", photo = mpbase64, role = Role.PATATEHOMME))
                profilDao.insertProfil(Profil(nom = "Madame Patate", photo = madamebase64, role = Role.PATATEFEMME))
            }

            withContext(Dispatchers.Main) {
                isDataReady = true
            }
        }

        setContent {
            ProjetVideTheme {
                if (isDataReady) {
                    MainNavigation(profilDao)
                }
            }
        }
    }
}

@Composable
fun MainNavigation(profilDao: ProfilDao) {
    var afficherEcranAjout by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    if (afficherEcranAjout) {
        EcranAjoutProfil(
            profilDao = profilDao,
            onProfilCree = {
                afficherEcranAjout = false
                refreshTrigger++ // Déclenche le rechargement de la liste principale
            },
            onAnnuler = { afficherEcranAjout = false }
        )
    } else {
        ProfilLayout(
            profilDao = profilDao,
            refreshTrigger = refreshTrigger,
            onAllerALAjout = { afficherEcranAjout = true }
        )
    }
}

@Composable
fun ProfilLayout(profilDao: ProfilDao, refreshTrigger: Int, onAllerALAjout: () -> Unit) {
    var listeProfils by remember { mutableStateOf<List<Profil>>(listOf()) }
    var currentIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTrigger) {
        listeProfils = profilDao.getAllUsers()
    }

    if (listeProfils.isNotEmpty()) {
        val profilActuel = listeProfils[currentIndex % listeProfils.size]
        val photo = decodeBase64ToBitmap(profilActuel.photo)

        val backgroundColor = when (profilActuel.role) {
            Role.PATATEHOMME -> Color(0xFFBBDEFB) // Bleu
            Role.PATATEFEMME -> Color(0xFFF8BBD0) // Rose
            Role.CHAUFFEUR -> Color(0xFFFFE082)    // Orange
            Role.PASSAGER -> Color(0xFFC8E6C9)     // Vert
            Role.ADMIN -> Color(0xFFE1BEE7)        // Violet
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = backgroundColor
        ) {
            Box(modifier = Modifier.fillMaxSize()) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            currentIndex = (currentIndex + 1) % listeProfils.size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (photo != null) {
                            Image(
                                bitmap = photo.asImageBitmap(),
                                contentDescription = "Photo",
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        } else {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = "Défaut",
                                modifier = Modifier.size(200.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = profilActuel.nom, style = MaterialTheme.typography.headlineMedium)
                        Text(text = "Rôle: ${profilActuel.role.name}", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "(Touchez l'écran pour passer au profil suivant)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                Button(
                    onClick = onAllerALAjout,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 48.dp)
                ) {
                    Text("Ajouter un nouveau profil")
                }
            }
        }
    } else {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Aucun profil enregistré.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onAllerALAjout) {
                        Text("Créer le premier profil")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAjoutProfil(profilDao: ProfilDao, onProfilCree: () -> Unit, onAnnuler: () -> Unit) {
    var nom by remember { mutableStateOf("") }
    var roleSelectionne by remember { mutableStateOf(Role.PASSAGER) }
    var bitmapCapturee by remember { mutableStateOf<Bitmap?>(null) }
    var menuDeroulantOuvert by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            bitmapCapturee = bitmap
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Créer un Profil", style = MaterialTheme.typography.headlineLarge)

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.LightGray, RoundedCornerShape(16.dp))
                    .clickable { cameraLauncher.launch() },
                contentAlignment = Alignment.Center
            ) {
                if (bitmapCapturee != null) {
                    Image(
                        bitmap = bitmapCapturee!!.asImageBitmap(),
                        contentDescription = "Photo capturée",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Text(text = "Prendre une photo", color = Color.DarkGray)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                label = { Text("Nom complet") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            ExposedDropdownMenuBox(
                expanded = menuDeroulantOuvert,
                onExpandedChange = { menuDeroulantOuvert = !menuDeroulantOuvert }
            ) {
                TextField(
                    readOnly = true,
                    value = roleSelectionne.name,
                    onValueChange = {},
                    label = { Text("Rôle") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuDeroulantOuvert) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = menuDeroulantOuvert,
                    onDismissRequest = { menuDeroulantOuvert = false }
                ) {
                    Role.values().forEach { role ->
                        DropdownMenuItem(
                            text = { Text(role.name) },
                            onClick = {
                                roleSelectionne = role
                                menuDeroulantOuvert = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = onAnnuler,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                ) {
                    Text("Annuler")
                }
                Button(
                    enabled = nom.isNotBlank() && bitmapCapturee != null,
                    onClick = {
                        coroutineScope.launch(Dispatchers.IO) {
                            val chaineBase64 = encodeJpegToBase64(bitmapCapturee!!)
                            profilDao.insertProfil(
                                Profil(nom = nom, photo = chaineBase64, role = roleSelectionne)
                            )
                            withContext(Dispatchers.Main) {
                                onProfilCree()
                            }
                        }
                    }
                ) {
                    Text("Sauvegarder")
                }
            }
        }
    }
}
fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
    return try {
        val cleanString = base64Str.replace("\\s".toRegex(), "")
            .replace("\n", "")
            .replace("\r", "")
        val decodedBytes = Base64.decode(cleanString, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        null
    }
}
fun encodeJpegToBase64(bitmap: Bitmap, quality: Int = 90): String {
    return try {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        Base64.encodeToString(byteArray, Base64.NO_WRAP)
    } catch (e: Exception) {
        ""
    }
}

