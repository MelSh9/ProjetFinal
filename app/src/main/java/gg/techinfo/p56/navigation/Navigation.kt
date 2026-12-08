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
import gg.techinfo.p56.ui.EcranSelectionProfil
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import gg.techinfo.p56.data.Livre



// Les écrans de l'application
enum class EcranApplication(val titre: String) {
    SelectionProfil("Sélection du profil"),
    CreationProfil("Créer un profil"),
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

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(uiState.messageBibliotheque) {

        uiState.messageBibliotheque?.let { message ->

            snackbarHostState.showSnackbar(message)

            biblioViewModel.effacerMessageBibliotheque()
        }
    }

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
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        bottomBar = {

            if (
                ecranActuel != EcranApplication.Details.name &&
                        ecranActuel != EcranApplication.SelectionProfil.name &&
                        ecranActuel != EcranApplication.CreationProfil.name
            ) {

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
            startDestination = EcranApplication.SelectionProfil.name,
            modifier = Modifier
                .padding(paddingInterieur)
        ) {

            composable(EcranApplication.SelectionProfil.name) {

                EcranSelectionProfil(
                    profils = uiState.profils,
                    profilCharge = uiState.profilCharge,

                    onProfilChoisi = { id ->

                        biblioViewModel.selectionnerProfil(id)

                        navController.navigate(
                            EcranApplication.Accueil.name
                        ) {
                            popUpTo(
                                EcranApplication.SelectionProfil.name
                            ) {
                                inclusive = true
                            }
                        }
                    },

                    onCreerProfil = {

                        navController.navigate(
                            EcranApplication.CreationProfil.name
                        )
                    },

                    onInvite = {

                        biblioViewModel.deconnecterProfil()

                        navController.navigate(
                            EcranApplication.Accueil.name
                        ) {
                            popUpTo(
                                EcranApplication.SelectionProfil.name
                            ) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(EcranApplication.CreationProfil.name) {

                var creationDemandee by remember {
                    mutableStateOf(false)
                }

                val ancienId = remember {
                    uiState.profil?.id
                }

                LaunchedEffect(
                    uiState.profil,
                    uiState.operationProfil
                ) {

                    if (
                        creationDemandee &&
                        !uiState.operationProfil &&
                        uiState.profil != null &&
                        uiState.profil?.id != ancienId
                    ) {
                        navController.popBackStack()
                    }
                }

                EcranProfil(
                    profil = null,
                    profilCharge = uiState.profilCharge,
                    operationProfil = uiState.operationProfil,
                    erreurProfil = uiState.erreurProfil,

                    onEnregistrer = { nom, photo, roles ->

                        creationDemandee = true

                        biblioViewModel.creerProfil(
                            nom,
                            photo,
                            roles
                        )
                    },

                    onSupprimer = {}
                )
            }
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
                        profilActif = uiState.profilCharge &&
                                uiState.profil != null,

                        statutInitial = uiState.livresSauvegardes
                            .find { it.idLivre == livre.id }
                            ?.statut ?: "À lire",

                        onRetour = {
                            navController.popBackStack()
                        },

                        onAjouter = { statut ->
                            biblioViewModel.ajouterLivre(statut)
                        },

                        onSelectionProfil = {
                            navController.navigate(
                                EcranApplication.SelectionProfil.name
                            ) {
                                popUpTo(navController.graph.id) {
                                    inclusive = false
                                }
                            }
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

                if (!uiState.profilCharge) {

                    CircularProgressIndicator()

                } else if (uiState.profil == null) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "Profil requis",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Vous devez créer ou sélectionner un profil pour accéder à votre bibliothèque personnelle."
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                navController.navigate(
                                    EcranApplication.SelectionProfil.name
                                ) {
                                    popUpTo(navController.graph.id) {
                                        inclusive = false
                                    }
                                }
                            }
                        ) {
                            Text("Sélectionner un profil")
                        }
                    }

                } else {


                    EcranBiblioUtilisateur(
                        livres = uiState.livresSauvegardes,

                        onRetirer = { idLivre ->
                            biblioViewModel.retirerLivre(idLivre)
                        },

                        onModifierStatut = { idLivre, statut ->
                            biblioViewModel.modifierStatut(
                                idLivre,
                                statut
                            )
                        },

                        onLivreChoisi = { livreSauvegarde ->

                            val livre = Livre(
                                id = livreSauvegarde.idLivre,
                                titre = livreSauvegarde.titre,
                                auteurs = listOf(livreSauvegarde.auteur),
                                annee = livreSauvegarde.annee,
                                couverture = livreSauvegarde.couverture
                            )

                            biblioViewModel.selectionnerLivre(livre)

                            navController.navigate(
                                EcranApplication.Details.name
                            )
                        }
                    )

                }
            }


            // Écran du profil

            composable(EcranApplication.Profil.name) {

                if (!uiState.profilCharge) {

                    CircularProgressIndicator()

                } else if (uiState.profil == null) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "Mode invité",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Vous devez créer ou sélectionner un profil."
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                navController.navigate(
                                    EcranApplication.SelectionProfil.name
                                ) {
                                    popUpTo(navController.graph.id) {
                                        inclusive = false
                                    }
                                }
                            }
                        ) {
                            Text("Sélectionner un profil")
                        }
                    }

                } else {

                    EcranProfil(
                        profil = uiState.profil,
                        profilCharge = uiState.profilCharge,
                        operationProfil = uiState.operationProfil,
                        erreurProfil = uiState.erreurProfil,

                        onEnregistrer = { nom, photo, roles ->
                            biblioViewModel.enregistrerProfil(
                                nom, photo, roles
                            )
                        },

                        onSupprimer = {
                            biblioViewModel.supprimerProfil()
                        },

                        onChangerProfil = {

                            biblioViewModel.deconnecterProfil()

                            navController.navigate(
                                EcranApplication.SelectionProfil.name
                            ) {
                                popUpTo(navController.graph.id) {
                                    inclusive = false
                                }
                            }
                        },

                        onDeconnexion = {

                            biblioViewModel.deconnecterProfil()

                            navController.navigate(
                                EcranApplication.Accueil.name
                            ) {
                                popUpTo(navController.graph.id) {
                                    inclusive = false
                                }
                            }
                        }
                    )
                }
            }

        }
    }
}
