package gg.techinfo.p56.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import gg.techinfo.p56.data.Livre
import gg.techinfo.p56.ui.*
import gg.techinfo.p56.viewmodel.BiblioViewModel


// Les différentes destinations de l'application.
enum class EcranApplication(val titre: String) {
    SelectionProfil("Sélection du profil"),
    CreationProfil("Créer un profil"),
    Accueil("Accueil"),
    Details("Détails"),
    BiblioUtilisateur("Bibliothèque"),
    Profil("Profil")
}


// Gère la navigation et relie les écrans au ViewModel.
@Composable
fun Navigation(
    navController: NavHostController = rememberNavController(),
    biblioViewModel: BiblioViewModel = viewModel(
        factory = BiblioViewModel.Factory
    )
) {

    // Observe les données du ViewModel.
    val uiState by biblioViewModel.uiState.collectAsState()

    // Affiche les messages de confirmation ou d'erreur.
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(uiState.messageBibliotheque) {
        uiState.messageBibliotheque?.let { message ->
            snackbarHostState.showSnackbar(message)
            biblioViewModel.effacerMessageBibliotheque()
        }
    }

    // Récupère l'écran actuellement affiché.
    val entreeActuelle by
    navController.currentBackStackEntryAsState()

    val ecranActuel = entreeActuelle?.destination?.route

    // Les trois destinations de la barre de navigation.
    val destinations = listOf(
        EcranApplication.Accueil to Icons.Default.Home,
        EcranApplication.BiblioUtilisateur to Icons.Default.List,
        EcranApplication.Profil to Icons.Default.Person
    )

    // Les écrans où la barre de navigation est cachée.
    val ecransSansBarre = listOf(
        EcranApplication.Details.name,
        EcranApplication.SelectionProfil.name,
        EcranApplication.CreationProfil.name
    )

    // Change d'écran en effaçant l'ancien historique.
    fun ouvrirSansHistorique(ecran: EcranApplication) {
        navController.navigate(ecran.name) {
            popUpTo(navController.graph.id) {
                inclusive = false
            }
        }
    }

    Scaffold(

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        bottomBar = {

            if (ecranActuel !in ecransSansBarre) {

                NavigationBar {

                    destinations.forEach { (ecran, icone) ->

                        NavigationBarItem(
                            selected = ecranActuel == ecran.name,

                            onClick = {
                                navController.navigate(ecran.name)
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

        // Définit les écrans et la destination de départ.
        NavHost(
            navController = navController,
            startDestination = EcranApplication.SelectionProfil.name,
            modifier = Modifier.padding(paddingInterieur)
        ) {

            // écran selection profile
            composable(EcranApplication.SelectionProfil.name) {

                EcranSelectionProfil(
                    profils = uiState.profils,
                    profilCharge = uiState.profilCharge,

                    onProfilChoisi = { id ->
                        biblioViewModel.selectionnerProfil(id)
                        ouvrirSansHistorique(EcranApplication.Accueil)
                    },

                    onCreerProfil = {
                        navController.navigate(
                            EcranApplication.CreationProfil.name
                        )
                    },

                    onInvite = {
                        biblioViewModel.deconnecterProfil()
                        ouvrirSansHistorique(EcranApplication.Accueil)
                    }
                )
            }


            // écran creation profile
            composable(EcranApplication.CreationProfil.name) {

                // Vérifie si l'utilisateur a demandé de créer un profil.
                var creationDemandee by remember {
                    mutableStateOf(false)
                }

                // Conserve l'identifiant de l'ancien profil.
                val ancienId = remember {
                    uiState.profil?.id
                }

                // Retourne à la sélection lorsque le profil est créé.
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
                            nom, photo, roles
                        )
                    },

                    onSupprimer = {},

                    onRetour = {
                        navController.popBackStack()
                    }
                )
            }


            // écran acceuil
            composable(EcranApplication.Accueil.name) {

                EcranAccueil(
                    livres = uiState.livres,
                    chargement = uiState.chargement,
                    erreur = uiState.erreur,

                    // Recherche les livres avec l'API.
                    onRecherche = { recherche ->
                        biblioViewModel.rechercherLivres(recherche)
                    },

                    // Sélectionne un livre et affiche ses détails.
                    onLivreChoisi = { livre ->
                        biblioViewModel.selectionnerLivre(livre)

                        navController.navigate(
                            EcranApplication.Details.name
                        )
                    }
                )
            }


            // écran détails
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

                        // Vérifie si un profil est actif.
                        profilActif = uiState.profilCharge &&
                                uiState.profil != null,

                        // Récupère le statut du livre s'il est enregistré.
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
                            ouvrirSansHistorique(
                                EcranApplication.SelectionProfil
                            )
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


            // écran bibliothèque
            composable(EcranApplication.BiblioUtilisateur.name) {

                if (!uiState.profilCharge) {

                    CircularProgressIndicator()

                } else if (uiState.profil == null) {

                    // Empêche les invités d'accéder à une bibliothèque.
                    EcranProfilRequis(
                        titre = "Profil requis",
                        message = "Vous devez créer ou sélectionner un profil pour accéder à votre bibliothèque personnelle.",
                        onSelectionProfil = {
                            ouvrirSansHistorique(
                                EcranApplication.SelectionProfil
                            )
                        }
                    )

                } else {

                    EcranBiblioUtilisateur(
                        livres = uiState.livresSauvegardes,

                        onRetirer = { idLivre ->
                            biblioViewModel.retirerLivre(idLivre)
                        },

                        onModifierStatut = { idLivre, statut ->
                            biblioViewModel.modifierStatut(
                                idLivre, statut
                            )
                        },

                        // Convertit le livre sauvegardé en Livre.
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
                        },

                        // Vérifie si le profil peut écrire des critiques.
                        peutCritiquer = uiState.profil?.roles
                            ?.split(",")
                            ?.any {
                                it.trim() == "Critique littéraire"
                            } == true,

                        onModifierCritique = { idLivre, critique ->
                            biblioViewModel.modifierCritique(
                                idLivre, critique
                            )
                        }
                    )
                }
            }


            // écran profil
            composable(EcranApplication.Profil.name) {

                if (!uiState.profilCharge) {

                    CircularProgressIndicator()

                } else if (uiState.profil == null) {

                    EcranProfilRequis(
                        titre = "Mode invité",
                        message = "Vous devez créer ou sélectionner un profil.",
                        onSelectionProfil = {
                            ouvrirSansHistorique(
                                EcranApplication.SelectionProfil
                            )
                        }
                    )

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

                        // Retourne à la sélection des profils.
                        onChangerProfil = {
                            biblioViewModel.deconnecterProfil()

                            ouvrirSansHistorique(
                                EcranApplication.SelectionProfil
                            )
                        },

                        // Retourne à l'accueil en mode invité.
                        onDeconnexion = {
                            biblioViewModel.deconnecterProfil()

                            ouvrirSansHistorique(
                                EcranApplication.Accueil
                            )
                        }
                    )
                }
            }
        }
    }
}


// Affiche un message lorsqu'aucun profil n'est sélectionné.
@Composable
private fun EcranProfilRequis(
    titre: String,
    message: String,
    onSelectionProfil: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = titre,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(message)

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onSelectionProfil) {
            Text("Sélectionner un profil")
        }
    }
}