package gg.techinfo.p56.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.Livre
import gg.techinfo.p56.network.LivreApiService
import gg.techinfo.p56.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import gg.techinfo.p56.ApplicationBiblio
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.DepotProfils
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import gg.techinfo.p56.data.LivreSauvegarde
import gg.techinfo.p56.data.DepotLivresSauvegardes
import kotlinx.coroutines.flow.collectLatest
import com.google.gson.Gson
import gg.techinfo.p56.data.ResultatRecherche
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BiblioUiState(
    val livreSelectionne: Livre? = null,
    val livres: List<Livre> = emptyList(),
    val chargement: Boolean = false,
    val erreur: String? = null,
    val description: String = "",

    val profils: List<Profil> = emptyList(),
    val profil: Profil? = null,
    val profilCharge: Boolean = false,
    val operationProfil: Boolean = false,
    val erreurProfil: String? = null,

    val livresSauvegardes: List<LivreSauvegarde> = emptyList(),
    val messageBibliotheque: String? = null

)

class BiblioViewModel(
    private val depotProfils: DepotProfils,
    private val depotLivresSauvegardes: DepotLivresSauvegardes,
    private val api: LivreApiService = RetrofitClient.api,
    private val lireJson: (() -> String)? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(BiblioUiState())

    private val profilActifId = MutableStateFlow<Int?>(null)

    // Observe les profils et charge la bibliothèque du profil actif. Les données se mettent à
    // jour lorsque Room ou le profil actif change.
    init {
        viewModelScope.launch {

            combine(
                depotProfils.getProfils(),
                profilActifId
            ) { profils, id ->

                Pair(
                    profils,
                    profils.find { it.id == id }
                )

            }.collectLatest { (profils, profil) ->

                _uiState.update {
                    it.copy(
                        profils = profils,
                        profil = profil,
                        profilCharge = true,
                        livresSauvegardes =
                            if (it.profil?.id == profil?.id) {
                                it.livresSauvegardes
                            } else {
                                emptyList()
                            }
                    )
                }

                if (profil != null) {

                    depotLivresSauvegardes
                        .getLivres(profil.id)
                        .collect { livres ->

                            if (profilActifId.value == profil.id) {
                                _uiState.update {
                                    it.copy(livresSauvegardes = livres)
                                }
                            }
                        }
                }
            }
        }
    }

    private var requeteDescription: Job? = null

    val uiState: StateFlow<BiblioUiState> =
        _uiState.asStateFlow()


    // Sélectionne un livre, annule la demande de résumé précédente et récupère sa description
    // avec l’API.
    fun selectionnerLivre(livre: Livre) {

        requeteDescription?.cancel()

        _uiState.update {
            it.copy(
                livreSelectionne = livre,
                description = "Chargement du résumé..."
            )
        }

        requeteDescription = viewModelScope.launch {

            try {

                val id = livre.id.substringAfterLast("/")

                val resultat = api.getDetailsLivre(id)

                val descriptionJson = resultat.get("description")

                val resume = when {

                    descriptionJson?.isJsonPrimitive == true ->
                        descriptionJson.asString

                    descriptionJson?.isJsonObject == true ->
                        descriptionJson.asJsonObject
                            .get("value")
                            ?.takeIf { it.isJsonPrimitive }
                            ?.asString

                    else -> null
                }

                _uiState.update {
                    it.copy(
                        description = resume
                            ?.takeIf { it.isNotBlank() }
                            ?: "Aucun résumé disponible."
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        description =
                            "Impossible de récupérer le résumé."
                    )
                }
            }
        }
    }

    // Recherche des livres avec l’API Open Library et met à jour les résultats, le chargement ou
    // le message d’erreur.
    fun rechercherLivres(recherche: String) {

        if (recherche.isBlank() || _uiState.value.chargement) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    chargement = true,
                    erreur = null
                )
            }

            try {

                val resultat = try {
                    // Récupère les livres avec l'API.
                    api.getLivres(recherche.trim())

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {

                    // Utilise le JSON local si l'API ne fonctionne pas.
                    if (!recherche.contains("hunger games", ignoreCase = true)) {
                        throw e
                    }

                    withContext(Dispatchers.IO) {
                        val json = lireJson?.invoke() ?: throw e

                        Gson().fromJson(json, ResultatRecherche::class.java)
                    }
                }

                _uiState.update {
                    it.copy(
                        livres = resultat.livres,
                        chargement = false
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        chargement = false,
                        erreur = "Impossible de récupérer les livres."
                    )
                }
            }
        }
    }

    // Crée un nouveau profil en appelant sauvegarderProfil avec un identifiant null.
    fun creerProfil(
        nom: String,
        photo: String?,
        roles: List<String>
    ) {
        sauvegarderProfil(nom, photo, roles, null)
    }

    // Modifie le profil actif en envoyant son identifiant à sauvegarderProfil.
    fun enregistrerProfil(
        nom: String,
        photo: String?,
        roles: List<String>
    ) {

        val id = profilActifId.value ?: return

        sauvegarderProfil(
            nom,
            photo,
            roles,
            id
        )
    }

    // Vérifie le nom et le rôle, puis ajoute un nouveau profil ou modifie un profil existant
    // dans Room.
    private fun sauvegarderProfil(
        nom: String,
        photo: String?,
        roles: List<String>,
        id: Int?
    ) {

        if (nom.isBlank() ||
            roles.size != 1 ||
            roles.firstOrNull() !in listOf("Lecteur", "Critique littéraire") ||
            _uiState.value.operationProfil
        ) {
            return
        }

        _uiState.update {
            it.copy(
                operationProfil = true,
                erreurProfil = null
            )
        }

        viewModelScope.launch {

            try {

                val profil = Profil(
                    id = id ?: 0,
                    nom = nom.trim(),
                    photo = photo,
                    roles = roles.joinToString(", ")
                )

                if (id == null) {

                    val nouvelId =
                        depotProfils.insert(profil)

                    profilActifId.value = nouvelId.toInt()

                } else {

                    depotProfils.update(profil)
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        erreurProfil =
                            "Impossible d'enregistrer le profil."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(operationProfil = false)
                }
            }
        }
    }

    // Supprime le profil actif de Room et remet son identifiant à null.
    fun supprimerProfil() {

        if (_uiState.value.operationProfil) return

        val profil = _uiState.value.profil ?: return

        _uiState.update {
            it.copy(
                operationProfil = true,
                erreurProfil = null
            )
        }

        viewModelScope.launch {

            try {

                depotProfils.delete(profil)

                profilActifId.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        erreurProfil =
                            "Impossible de supprimer le profil."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(operationProfil = false)
                }
            }
        }
    }

    // Sélectionne un profil par son identifiant et vide la bibliothèque affichée avant de
    // charger ses livres.
    fun selectionnerProfil(id: Int) {

        if (_uiState.value.operationProfil) return

        val profil = _uiState.value.profils
            .find { it.id == id } ?: return

        if (profilActifId.value == id) return

        profilActifId.value = id

        _uiState.update {
            it.copy(
                profil = profil,
                livresSauvegardes = emptyList(),
                erreurProfil = null,
                messageBibliotheque = null
            )
        }
    }

    // Retire le profil actif et vide la bibliothèque affichée sans supprimer les données de
    // Room.
    fun deconnecterProfil() {

        if (_uiState.value.operationProfil) return

        profilActifId.value = null

        _uiState.update {
            it.copy(
                profil = null,
                livresSauvegardes = emptyList(),
                erreurProfil = null,
                messageBibliotheque = null
            )
        }
    }

    // Vérifie le profil et le statut, puis enregistre le livre sélectionné dans la bibliothèque
    // du profil actif.
    fun ajouterLivre(statut: String) {

        val profilId = profilActifId.value ?: return
        val livre = _uiState.value.livreSelectionne ?: return

        if (_uiState.value.profil?.id != profilId ||
            _uiState.value.operationProfil) return

        if (statut !in listOf("À lire", "En cours", "Terminé")) {
            return
        }

        viewModelScope.launch {

            try {

                val livreSauvegarde = LivreSauvegarde(
                    profilId = profilId,
                    idLivre = livre.id,
                    titre = livre.titre,
                    auteur = livre.auteurs?.joinToString(", ")
                        ?: "Auteur inconnu",
                    annee = livre.annee,
                    couverture = livre.couverture,
                    statut = statut
                )

                depotLivresSauvegardes.insert(livreSauvegarde)

                if (profilActifId.value == profilId) {
                    _uiState.update {
                        it.copy(
                            messageBibliotheque =
                                "Livre ajouté à votre bibliothèque."
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (profilActifId.value == profilId) {
                    _uiState.update {
                        it.copy(
                            messageBibliotheque =
                                "Impossible d'ajouter le livre."
                        )
                    }
                }
            }
        }
    }

    // Retire un livre de la bibliothèque du profil actif en utilisant les identifiants du profil
    // et du livre.
    fun retirerLivre(idLivre: String) {

        val profilId = profilActifId.value ?: return

        if (_uiState.value.profil?.id != profilId ||
            _uiState.value.operationProfil) return

        viewModelScope.launch {
            depotLivresSauvegardes.delete(
                profilId,
                idLivre
            )
        }
    }

    // Vérifie le nouveau statut et le modifie dans Room pour le livre du profil actif.
    fun modifierStatut(
        idLivre: String,
        statut: String
    ) {

        val profilId = profilActifId.value ?: return

        if (_uiState.value.profil?.id != profilId ||
            _uiState.value.operationProfil) return

        if (statut !in listOf("À lire", "En cours", "Terminé")) {
            return
        }

        viewModelScope.launch {
            depotLivresSauvegardes.update(
                profilId,
                idLivre,
                statut
            )
        }
    }

    // Permet au critique littéraire d’enregistrer, de modifier ou de supprimer sa critique (null
    // pour la supprimer).
    fun modifierCritique(
        idLivre: String,
        critique: String?
    ) {
        val profilId = profilActifId.value ?: return
        val profil = _uiState.value.profil ?: return

        if (profil.id != profilId ||
            _uiState.value.operationProfil) return

        val roles = profil.roles.split(",")
            .map { it.trim() }

        if ("Critique littéraire" !in roles) return

        val critiqueFinale = critique
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        viewModelScope.launch {
            try {
                depotLivresSauvegardes.updateCritique(
                    profilId,
                    idLivre,
                    critiqueFinale
                )

                if (profilActifId.value == profilId) {
                    _uiState.update {
                        it.copy(
                            messageBibliotheque =
                                if (critiqueFinale == null) {
                                    "Critique supprimée."
                                } else {
                                    "Critique enregistrée."
                                }
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                if (profilActifId.value == profilId) {
                    _uiState.update {
                        it.copy(
                            messageBibliotheque =
                                "Impossible de modifier la critique."
                        )
                    }
                }
            }
        }
    }


    // Efface le message de la bibliothèque après son affichage.
    fun effacerMessageBibliotheque() {
        _uiState.update {
            it.copy(messageBibliotheque = null)
        }
    }

    // Contient la Factory qui crée le ViewModel avec les dépôts fournis par ApplicationBiblio.
    companion object {

        val Factory = viewModelFactory {
            initializer {

                val application =
                    this[APPLICATION_KEY] as ApplicationBiblio

                BiblioViewModel(
                    depotProfils =
                        application.container.depotProfils,

                    depotLivresSauvegardes =
                        application.container.depotLivresSauvegardes,

                    // Lit le fichier JSON dans le dossier assets.
                    lireJson = {
                        application.assets
                            .open("livres.json")
                            .bufferedReader()
                            .use { it.readText() }
                    }
                )
            }
        }
    }
}
