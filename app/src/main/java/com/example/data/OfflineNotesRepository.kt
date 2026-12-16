package com.example.data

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_notes")
data class LocalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val paletteId: String = "notes",
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LocalNoteDao {
    @Query("SELECT * FROM local_notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeAllNotes(): Flow<List<LocalNoteEntity>>

    @Query("SELECT * FROM local_notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): LocalNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: LocalNoteEntity): Long

    @Query("DELETE FROM local_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}

@Database(entities = [LocalNoteEntity::class], version = 1, exportSchema = false)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun localNoteDao(): LocalNoteDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "tilecard_launcher_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class OfflineNotesRepository(private val dao: LocalNoteDao) {

    fun observeNotes(): Flow<List<LocalNoteEntity>> = dao.observeAllNotes()

    suspend fun addNote(
        title: String,
        body: String,
        paletteId: String,
        pinned: Boolean
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        dao.upsertNote(
            LocalNoteEntity(
                title = title.trim(),
                body = body.trim(),
                paletteId = paletteId,
                pinned = pinned,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateNote(
        noteId: Long,
        title: String,
        body: String,
        paletteId: String,
        pinned: Boolean
    ): Result<Unit> = runCatching {
        val existing = dao.getNoteById(noteId)
        val now = System.currentTimeMillis()
        dao.upsertNote(
            LocalNoteEntity(
                id = noteId,
                title = title.trim(),
                body = body.trim(),
                paletteId = paletteId,
                pinned = pinned,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteNote(noteId: Long): Result<Unit> = runCatching {
        dao.deleteNoteById(noteId)
    }
}
