
package gg.techinfo.p56.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Profil::class],
    version = 2,
    exportSchema = false
)
abstract class ProfilBaseDeDonnees : RoomDatabase() {

    abstract fun profilDao(): ProfilDao

    companion object {

        @Volatile
        private var Instance: ProfilBaseDeDonnees? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE profils_nouveau (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nom TEXT NOT NULL,
                        photo TEXT,
                        roles TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO profils_nouveau (id, nom, photo, roles)
                    SELECT id, nom, photo, roles FROM profils
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE profils")

                db.execSQL(
                    "ALTER TABLE profils_nouveau RENAME TO profils"
                )
            }
        }

        fun getBaseDeDonnees(
            context: Context
        ): ProfilBaseDeDonnees {

            return Instance ?: synchronized(this) {

                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProfilBaseDeDonnees::class.java,
                    "biblio_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
