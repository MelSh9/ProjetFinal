package gg.techinfo.p56.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfilDao {

    @Insert
    suspend fun insert(profil: Profil)

    @Update
    suspend fun update(profil: Profil)

    @Delete
    suspend fun delete(profil: Profil)

    @Query("SELECT * FROM profils WHERE id = 1")
    fun getProfil(): Flow<Profil?>
}