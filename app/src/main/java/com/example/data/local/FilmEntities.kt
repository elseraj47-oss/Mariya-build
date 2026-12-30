package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val categoryName: String,
    val isHorror: Boolean,
    val isMythology: Boolean,
    val languageName: String,
    val durationMinutes: Int,
    val characterCount: Int,
    val atmosphere: String,
    val openingHook: String,
    val endingStyle: String,
    val narrationStyle: String,
    val storyContent: String,
    val scenesJson: String,
    val dialoguesJson: String,
    val videoPromptsJson: String,
    val attachedCharacterIdsJson: String,
    val audioPlanJson: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ageCategory: String,
    val gender: String,
    val faceDescription: String,
    val hairstyle: String,
    val clothing: String,
    val bodyAppearance: String,
    val personality: String,
    val voiceDescription: String,
    val specialCharacteristics: String,
    val referenceImagePath: String = "",
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM projects")
    suspend fun deleteAll()
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(character: CharacterEntity)

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM characters")
    suspend fun deleteAll()
}

@Database(
    entities = [ProjectEntity::class, CharacterEntity::class],
    version = 2,
    exportSchema = false
)
abstract class FilmDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun characterDao(): CharacterDao

    companion object {
        @Volatile
        private var instance: FilmDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE projects ADD COLUMN audioPlanJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE characters ADD COLUMN referenceImagePath TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): FilmDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FilmDatabase::class.java,
                    "mariya_film_studio.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
