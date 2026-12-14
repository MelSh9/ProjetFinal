package gg.techinfo.p56.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LivreSauvegardeDao {


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insererSiAbsent(
        livre: LivreSauvegarde
    ): Long

    @Transaction
    suspend fun insert(livre: LivreSauvegarde) {

        val resultat = insererSiAbsent(livre)

        if (resultat == -1L) {
            update(
                livre.profilId,
                livre.idLivre,
                livre.statut
            )
        }
    }


    @Query("""
        SELECT * FROM livres_sauvegardes
        WHERE profilId = :profilId
        ORDER BY titre ASC
    """)
    fun getLivres(profilId: Int): Flow<List<LivreSauvegarde>>

    @Query("""
        UPDATE livres_sauvegardes
        SET statut = :statut
        WHERE profilId = :profilId
        AND idLivre = :idLivre
    """)
    suspend fun update(
        profilId: Int,
        idLivre: String,
        statut: String
    )

    @Query("""
        DELETE FROM livres_sauvegardes
        WHERE profilId = :profilId
        AND idLivre = :idLivre
    """)
    suspend fun delete(
        profilId: Int,
        idLivre: String
    )

    @Query("""
    UPDATE livres_sauvegardes
    SET critique = :critique
    WHERE profilId = :profilId
    AND idLivre = :idLivre
""")
    suspend fun updateCritique(
        profilId: Int,
        idLivre: String,
        critique: String?
    )


}