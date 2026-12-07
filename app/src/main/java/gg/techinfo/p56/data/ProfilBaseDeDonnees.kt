package gg.techinfo.p56.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Profil::class],
    version = 1,
    exportSchema = false
)
abstract class ProfilBaseDeDonnees : RoomDatabase() {

    abstract fun profilDao(): ProfilDao

    companion object {

        @Volatile
        private var Instance: ProfilBaseDeDonnees? = null

        fun getBaseDeDonnees(
            context: Context
        ): ProfilBaseDeDonnees {

            return Instance ?: synchronized(this) {

                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProfilBaseDeDonnees::class.java,
                    "biblio_database"
                )
                    .build()
                    .also { Instance = it }
            }
        }
    }
}