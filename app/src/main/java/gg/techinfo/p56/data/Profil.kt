package gg.techinfo.p56.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey
    val id: Int = 1,
    val nom: String,
    val photo: String?,
    val roles: String
)