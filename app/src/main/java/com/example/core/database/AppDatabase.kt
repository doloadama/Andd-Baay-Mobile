package com.example.core.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "fermes")
data class FermeEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val region: String,
    val superficie_totale: Double,
    val owner: String,
    val membres_count: Int,
    val projects_count: Int
)

@Entity(tableName = "projets")
data class ProjetEntity(
    @PrimaryKey val id: String,
    val fermeId: String,
    val nom: String,
    val culture: String,
    val superficie: Double,
    val statut: String, // en_cours, en_pause, cloture
    val etat_vegetatif: Int // 1..5 stars
)

@Entity(tableName = "taches")
data class TacheEntity(
    @PrimaryKey val id: String,
    val titre: String,
    val description: String,
    val projetId: String,
    val projetNom: String,
    val echeance: String,
    val statut: String, // a_faire, terminee
    val assignee: String,
    val pendingSync: Boolean = false
)

@Entity(tableName = "prix_marche")
data class PrixEntity(
    @PrimaryKey val id: String,
    val produit: String,
    val prix_moyen: Double,
    val variation_pct: Double,
    val region: String,
    val marche: String,
    val date: String
)

@Entity(tableName = "alertes_prix")
data class AlertePrixEntity(
    @PrimaryKey val id: String,
    val produit: String,
    val variation_pct: Double,
    val niveau: String, // warning, critique
    val message: String,
    val date: String
)

@Entity(tableName = "diagnostic_history")
data class DiagnosticEntity(
    @PrimaryKey val id: String,
    val imageUri: String,
    val symptomes: String,
    val resultatMaladie: String,
    val traitement: String,
    val timestamp: Long
)

@Entity(tableName = "pending_writes")
data class PendingWriteEntity(
    @PrimaryKey val id: String,
    val endpoint: String,
    val method: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

// --- Room DAOs ---

@Dao
interface LiveDao {
    // Ferme
    @Query("SELECT * FROM fermes")
    fun observeFermes(): Flow<List<FermeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFermes(fermes: List<FermeEntity>)

    @Query("DELETE FROM fermes WHERE id = :id")
    suspend fun deleteFermeById(id: String)

    // Projet
    @Query("SELECT * FROM projets WHERE fermeId = :fermeId")
    fun observeProjets(fermeId: String): Flow<List<ProjetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjets(projets: List<ProjetEntity>)

    // Tache
    @Query("SELECT * FROM taches")
    fun observeAllTaches(): Flow<List<TacheEntity>>

    @Query("SELECT * FROM taches WHERE assignee = :assignee")
    fun observeTachesForUser(assignee: String): Flow<List<TacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaches(taches: List<TacheEntity>)

    @Query("UPDATE taches SET statut = :statut, pendingSync = :pendingSync WHERE id = :id")
    suspend fun updateTacheStatus(id: String, statut: String, pendingSync: Boolean)

    // Prix
    @Query("SELECT * FROM prix_marche ORDER BY date DESC")
    fun observePrix(): Flow<List<PrixEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrix(prices: List<PrixEntity>)

    // Alertes
    @Query("SELECT * FROM alertes_prix ORDER BY date DESC")
    fun observeAlertes(): Flow<List<AlertePrixEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertes(alertes: List<AlertePrixEntity>)

    // Diagnostic
    @Query("SELECT * FROM diagnostic_history ORDER BY timestamp DESC")
    fun observeDiagnostics(): Flow<List<DiagnosticEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnostic(diagnostic: DiagnosticEntity)

    // Pending Writes
    @Query("SELECT * FROM pending_writes ORDER BY createdAt ASC")
    suspend fun getPendingWrites(): List<PendingWriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingWrite(write: PendingWriteEntity)

    @Query("DELETE FROM pending_writes WHERE id = :id")
    suspend fun deletePendingWrite(id: String)
}

// --- AppDatabase class ---

@Database(
    entities = [
        FermeEntity::class,
        ProjetEntity::class,
        TacheEntity::class,
        PrixEntity::class,
        AlertePrixEntity::class,
        DiagnosticEntity::class,
        PendingWriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LiveDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "andd_baay_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
