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
    suspend fun insert(profil: Profil): Long

    @Update
    suspend fun update(profil: Profil)

    @Delete
    suspend fun delete(profil: Profil)

    @Query("SELECT * FROM profils ORDER BY nom ASC")
    fun getProfils(): Flow<List<Profil>>

    @Query("SELECT * FROM profils WHERE id = :id")
    fun getProfil(id: Int = 1): Flow<Profil?>
}