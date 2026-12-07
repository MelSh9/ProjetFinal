package gg.techinfo.p56.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nom: String,
    val photo: String?,
    val roles: String
)