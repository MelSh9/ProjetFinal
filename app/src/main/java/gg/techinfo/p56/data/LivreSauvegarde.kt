package gg.techinfo.p56.data

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "livres_sauvegardes",
    primaryKeys = ["profilId", "idLivre"],
    foreignKeys = [
        ForeignKey(
            entity = Profil::class,
            parentColumns = ["id"],
            childColumns = ["profilId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LivreSauvegarde(
    val profilId: Int,
    val idLivre: String,
    val titre: String,
    val auteur: String,
    val annee: Int?,
    val couverture: Int?,
    val statut: String,
    val critique: String? = null
)
