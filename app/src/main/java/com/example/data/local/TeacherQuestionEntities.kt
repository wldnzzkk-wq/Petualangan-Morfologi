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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_questions")
data class CustomQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CustomQuestionDao {
    @Query("SELECT * FROM custom_questions ORDER BY createdAt ASC, id ASC")
    fun observeAll(): Flow<List<CustomQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomQuestionEntity): Long

    @Update
    suspend fun update(entity: CustomQuestionEntity)

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM custom_questions")
    suspend fun deleteAll()
}

@Database(
    entities = [CustomQuestionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customQuestionDao(): CustomQuestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "negeri_morfologi_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
