
package gg.techinfo.p56.data

import kotlinx.coroutines.flow.Flow

interface DepotLivresSauvegardes {

    fun getLivres(
        profilId: Int
    ): Flow<List<LivreSauvegarde>>

    suspend fun insert(livre: LivreSauvegarde)

    suspend fun update(
        profilId: Int,
        idLivre: String,
        statut: String
    )

    suspend fun delete(
        profilId: Int,
        idLivre: String
    )

    suspend fun updateCritique(
        profilId: Int,
        idLivre: String,
        critique: String?
    )
}

class DepotLivresSauvegardesLocal(
    private val livreDao: LivreSauvegardeDao
) : DepotLivresSauvegardes {

    override fun getLivres(
        profilId: Int
    ): Flow<List<LivreSauvegarde>> =
        livreDao.getLivres(profilId)

    override suspend fun insert(
        livre: LivreSauvegarde
    ) =
        livreDao.insert(livre)

    override suspend fun update(
        profilId: Int,
        idLivre: String,
        statut: String
    ) =
        livreDao.update(profilId, idLivre, statut)

    override suspend fun delete(
        profilId: Int,
        idLivre: String
    ) =
        livreDao.delete(profilId, idLivre)

    override suspend fun updateCritique(
        profilId: Int,
        idLivre: String,
        critique: String?
    ) = livreDao.updateCritique(
        profilId,
        idLivre,
        critique
    )
}
