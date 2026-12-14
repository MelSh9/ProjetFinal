package gg.techinfo.p56

import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import gg.techinfo.p56.data.*
import gg.techinfo.p56.network.LivreApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import gg.techinfo.p56.viewmodel.BiblioViewModel
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class BiblioViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: BiblioViewModel
    private lateinit var depotLivres: FauxDepotLivres

    private val livre = Livre(
        id = "/works/OL123W",
        titre = "Twisted Love",
        auteurs = listOf("Ana Huang"),
        annee = 2021,
        couverture = null
    )

    @Before
    fun preparerTests() {

        Dispatchers.setMain(dispatcher)

        depotLivres = FauxDepotLivres()

        viewModel = BiblioViewModel(
            depotProfils = FauxDepotProfils(),
            depotLivresSauvegardes = depotLivres,
            api = FausseApi()
        )
    }

    @After
    fun terminerTests() {

        viewModel.viewModelScope.cancel()

        Dispatchers.resetMain()
    }

    @Test
    fun selectionnerProfil() = runTest(dispatcher) {

        advanceUntilIdle()

        viewModel.selectionnerProfil(1)

        advanceUntilIdle()

        assertEquals(
            "Emma",
            viewModel.uiState.value.profil?.nom
        )
    }

    @Test
    fun deconnecterProfil() = runTest(dispatcher) {

        advanceUntilIdle()

        viewModel.selectionnerProfil(1)

        advanceUntilIdle()

        viewModel.deconnecterProfil()

        advanceUntilIdle()

        assertNull(viewModel.uiState.value.profil)

        assertTrue(
            viewModel.uiState.value.livresSauvegardes.isEmpty()
        )
    }

    @Test
    fun inviteNePeutPasAjouterLivre() = runTest(dispatcher) {

        advanceUntilIdle()

        viewModel.selectionnerLivre(livre)

        advanceUntilIdle()

        viewModel.ajouterLivre("À lire")

        advanceUntilIdle()

        assertTrue(depotLivres.livres.value.isEmpty())
    }

    @Test
    fun profilPeutAjouterLivre() = runTest(dispatcher) {

        advanceUntilIdle()

        viewModel.selectionnerProfil(1)
        viewModel.selectionnerLivre(livre)

        advanceUntilIdle()

        viewModel.ajouterLivre("À lire")

        advanceUntilIdle()

        val livresSauvegardes =
            viewModel.uiState.value.livresSauvegardes

        assertEquals(1, livresSauvegardes.size)

        assertEquals(
            "Twisted Love",
            livresSauvegardes.first().titre
        )

        assertEquals(
            "À lire",
            livresSauvegardes.first().statut
        )

        assertEquals(
            1,
            livresSauvegardes.first().profilId
        )
    }
}

// Faux dépôt de profils
private class FauxDepotProfils : DepotProfils {

    private val profils = MutableStateFlow(
        listOf(
            Profil(
                id = 1,
                nom = "Emma",
                photo = null,
                roles = "Lecteur"
            )
        )
    )

    override fun getProfils(): Flow<List<Profil>> =
        profils

    override fun getProfil(id: Int): Flow<Profil?> =
        profils.map { liste ->
            liste.find { it.id == id }
        }

    override suspend fun insert(profil: Profil): Long {

        val id = (profils.value.maxOfOrNull { it.id } ?: 0) + 1

        profils.value =
            profils.value + profil.copy(id = id)

        return id.toLong()
    }

    override suspend fun update(profil: Profil) {

        profils.value = profils.value.map {
            if (it.id == profil.id) profil else it
        }
    }

    override suspend fun delete(profil: Profil) {

        profils.value = profils.value.filter {
            it.id != profil.id
        }
    }
}

// Faux dépôt de livres sauvegardés
private class FauxDepotLivres : DepotLivresSauvegardes {

    val livres =
        MutableStateFlow<List<LivreSauvegarde>>(emptyList())

    override fun getLivres(
        profilId: Int
    ): Flow<List<LivreSauvegarde>> =

        livres.map { liste ->
            liste.filter { it.profilId == profilId }
        }

    override suspend fun insert(livre: LivreSauvegarde) {

        livres.value = livres.value.filterNot {
            it.profilId == livre.profilId &&
                    it.idLivre == livre.idLivre
        } + livre
    }

    override suspend fun update(
        profilId: Int,
        idLivre: String,
        statut: String
    ) {

        livres.value = livres.value.map {

            if (
                it.profilId == profilId &&
                it.idLivre == idLivre
            ) {
                it.copy(statut = statut)
            } else {
                it
            }
        }
    }

    override suspend fun delete(
        profilId: Int,
        idLivre: String
    ) {

        livres.value = livres.value.filterNot {
            it.profilId == profilId &&
                    it.idLivre == idLivre
        }
    }

    override suspend fun updateCritique(
        profilId: Int,
        idLivre: String,
        critique: String?
    ) {
        livres.update { liste ->
            liste.map { livre ->
                if (livre.profilId == profilId &&
                    livre.idLivre == idLivre
                ) {
                    livre.copy(critique = critique)
                } else {
                    livre
                }
            }
        }
    }
}

// Fausse API
private class FausseApi : LivreApiService {

    override suspend fun getLivres(
        recherche: String,
        limite: Int,
        champs: String
    ): ResultatRecherche {

        return ResultatRecherche(
            livres = emptyList()
        )
    }

    override suspend fun getDetailsLivre(
        id: String
    ): JsonObject {

        return JsonObject().apply {
            addProperty(
                "description",
                "Description du livre pour les tests."
            )
        }
    }
}
