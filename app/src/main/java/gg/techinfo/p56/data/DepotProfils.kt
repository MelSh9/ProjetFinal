package gg.techinfo.p56.data

import kotlinx.coroutines.flow.Flow

interface DepotProfils {

    fun getProfils(): Flow<List<Profil>>

    fun getProfil(id: Int = 1): Flow<Profil?>

    suspend fun insert(profil: Profil): Long

    suspend fun update(profil: Profil)

    suspend fun delete(profil: Profil)
}

class DepotProfilsLocal(
    private val profilDao: ProfilDao
) : DepotProfils {

    override fun getProfils(): Flow<List<Profil>> =
        profilDao.getProfils()

    override fun getProfil(id: Int): Flow<Profil?> =
        profilDao.getProfil(id)

    override suspend fun insert(profil: Profil): Long =
        profilDao.insert(profil)

    override suspend fun update(profil: Profil) =
        profilDao.update(profil)

    override suspend fun delete(profil: Profil) =
        profilDao.delete(profil)
}