package gg.techinfo.p56.data

import android.content.Context

interface AppContainer {

    val depotProfils: DepotProfils
}

class AppContainerLocal(
    private val context: Context
) : AppContainer {

    private val baseDeDonnees =
        ProfilBaseDeDonnees.getBaseDeDonnees(context)

    override val depotProfils: DepotProfils by lazy {
        DepotProfilsLocal(
            baseDeDonnees.profilDao()
        )
    }
}