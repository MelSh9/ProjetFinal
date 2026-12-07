package gg.techinfo.p56.data

import kotlinx.coroutines.flow.Flow

interface DepotProfils {

    fun getProfil(): Flow<Profil?>

    suspend fun insert(profil: Profil)

    suspend fun update(profil: Profil)

    suspend fun delete(profil: Profil)
}

class DepotProfilsLocal(
    private val profilDao: ProfilDao
) : DepotProfils {

    override fun getProfil(): Flow<Profil?> =
        profilDao.getProfil()

    override suspend fun insert(profil: Profil) =
        profilDao.insert(profil)

    override suspend fun update(profil: Profil) =
        profilDao.update(profil)

    override suspend fun delete(profil: Profil) =
        profilDao.delete(profil)
}