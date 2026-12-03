package gg.techinfo.p56
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.*
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

enum class Role {ADMIN, CHAUFFEUR, PASSAGER, PATATEHOMME, PATATEFEMME}

@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String,
    val photo: String,
    val role: Role
)

@Dao
interface ProfilDao {
    @Insert
    suspend fun insertProfil(profil: Profil)

    // Permet d'éditer un profil existant
    @Update
    suspend fun updateProfil(profil: Profil)

    @Query("SELECT * FROM profils")
    suspend fun getAllUsers(): List<Profil>

    @Delete
    suspend fun deleteUser(profil: Profil)
}

@Database(entities = [Profil::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): ProfilDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // la base de données est en mémoire vive
        // effacée à chaque redémarrage
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                // Remplacement par la base de données en mémoire
                val instance = Room.inMemoryDatabaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}

