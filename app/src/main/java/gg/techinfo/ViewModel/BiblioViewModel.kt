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
    val erreurProfil: String? = null
)

class BiblioViewModel(
    private val depotProfils: DepotProfils,
    private val api: LivreApiService = RetrofitClient.api
) : ViewModel() {
    private val _uiState = MutableStateFlow(BiblioUiState())

    private val profilActifId = MutableStateFlow<Int?>(null)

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

            }.collect { (profils, profil) ->

                _uiState.update {
                    it.copy(
                        profils = profils,
                        profil = profil,
                        profilCharge = true
                    )
                }
            }
        }
    }
    private var requeteDescription: Job? = null

    val uiState: StateFlow<BiblioUiState> =
        _uiState.asStateFlow()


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

                val resultat = api.getLivres(recherche.trim())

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


    fun creerProfil(
        nom: String,
        photo: String?,
        roles: List<String>
    ) {
        sauvegarderProfil(nom, photo, roles, null)
    }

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

    private fun sauvegarderProfil(
        nom: String,
        photo: String?,
        roles: List<String>,
        id: Int?
    ) {

        if (nom.isBlank() || roles.isEmpty() ||
            _uiState.value.operationProfil) {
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

    fun selectionnerProfil(id: Int) {

        if (_uiState.value.operationProfil) return

        if (_uiState.value.profils.any { it.id == id }) {

            profilActifId.value = id

            _uiState.update {
                it.copy(erreurProfil = null)
            }
        }
    }

    fun deconnecterProfil() {

        if (_uiState.value.operationProfil) return

        profilActifId.value = null

        _uiState.update {
            it.copy(erreurProfil = null)
        }
    }

    companion object {

        val Factory = viewModelFactory {
            initializer {

                val application =
                    this[APPLICATION_KEY] as ApplicationBiblio

                BiblioViewModel(
                    depotProfils = application.container.depotProfils
                )
            }
        }
    }
}
