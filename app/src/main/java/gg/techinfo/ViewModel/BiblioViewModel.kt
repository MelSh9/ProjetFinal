package gg.techinfo.p56.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.Livre
import gg.techinfo.p56.network.LivreApiService
import gg.techinfo.p56.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BiblioUiState(
    val livreSelectionne: Livre? = null,
    val livres: List<Livre> = emptyList(),
    val chargement: Boolean = false,
    val erreur: String? = null
)

class BiblioViewModel(
    private val api: LivreApiService = RetrofitClient.api
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiblioUiState())

    val uiState: StateFlow<BiblioUiState> =
        _uiState.asStateFlow()

    fun selectionnerLivre(livre: Livre) {
        _uiState.update {
            it.copy(
                livreSelectionne = livre
            )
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
}
