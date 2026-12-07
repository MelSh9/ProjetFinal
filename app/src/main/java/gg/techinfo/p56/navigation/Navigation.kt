package gg.techinfo.p56.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import gg.techinfo.p56.ui.EcranBiblioUtilisateur
import gg.techinfo.p56.ui.EcranProfil
import gg.techinfo.p56.ui.EcranAccueil
import gg.techinfo.p56.ui.EcranDetails
import gg.techinfo.p56.viewmodel.BiblioViewModel

// Les écrans de l'application
enum class EcranApplication(val titre: String) {
    Accueil("Accueil"),
    Details("Détails"),
    BiblioUtilisateur("Bibliothèque"),
    Profil("Profil")
}

@Composable
fun Navigation(
    navController: NavHostController = rememberNavController(),
    biblioViewModel: BiblioViewModel = viewModel(
        factory = BiblioViewModel.Factory
    )
) {
    val uiState by biblioViewModel.uiState.collectAsState()

    // Écran actuellement affiché
    val entreeActuelle by
    navController.currentBackStackEntryAsState()

    val ecranActuel = entreeActuelle?.destination?.route

    val destinations = listOf(
        EcranApplication.Accueil to Icons.Default.Home,
        EcranApplication.BiblioUtilisateur to Icons.Default.List,
        EcranApplication.Profil to Icons.Default.Person
    )

    Scaffold(

        bottomBar = {

            if (ecranActuel != EcranApplication.Details.name) {

                NavigationBar {

                    destinations.forEach { (ecran, icone) ->

                        NavigationBarItem(
                            selected = ecranActuel == ecran.name,

                            onClick = {
                                navController.navigate(ecran.name) {

                                    popUpTo(EcranApplication.Accueil.name) {
                                        saveState = true
                                    }

                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },

                            icon = {
                                Icon(
                                    imageVector = icone,
                                    contentDescription = ecran.titre
                                )
                            },

                            label = {
                                Text(ecran.titre)
                            }
                        )
                    }
                }
            }
        }

    ) { paddingInterieur ->

        NavHost(
            navController = navController,
            startDestination = EcranApplication.Accueil.name,
            modifier = Modifier
                .padding(paddingInterieur)
        ) {

            // Écran d'accueil
            composable(EcranApplication.Accueil.name) {

                EcranAccueil(
                    livres = uiState.livres,
                    chargement = uiState.chargement,
                    erreur = uiState.erreur,

                    onRecherche = { recherche ->
                        biblioViewModel.rechercherLivres(recherche)
                    },

                    onLivreChoisi = { livre ->

                        biblioViewModel.selectionnerLivre(livre)

                        navController.navigate(
                            EcranApplication.Details.name
                        )
                    }
                )
            }

            // Écran des détails
            composable(EcranApplication.Details.name) {

                val livre = uiState.livreSelectionne

                if (livre != null) {

                    EcranDetails(
                        titre = livre.titre,
                        auteur = livre.auteurs?.joinToString(", ")
                            ?: "Auteur inconnu",
                        annee = livre.annee ?: 0,
                        description = uiState.description,
                        couverture = livre.couverture,

                        onRetour = {
                            navController.popBackStack()
                        },

                        onAjouter = {
                        }
                    )

                } else {
                    TextButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Text("Retour")
                    }
                }
            }

            // Écran de la bibliothèque
            composable(EcranApplication.BiblioUtilisateur.name) {

                EcranBiblioUtilisateur()
            }

            // Écran du profil
            composable(EcranApplication.Profil.name) {

                EcranProfil(
                    profil = uiState.profil,
                    profilCharge = uiState.profilCharge,
                    operationProfil = uiState.operationProfil,
                    erreurProfil = uiState.erreurProfil,

                    onEnregistrer = { nom, photo, roles ->

                        biblioViewModel.enregistrerProfil(
                            nom,
                            photo,
                            roles
                        )
                    },

                    onSupprimer = {
                        biblioViewModel.supprimerProfil()
                    }
                )
            }
        }
    }
}
