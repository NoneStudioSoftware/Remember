package com.nootfond.remember.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.nootfond.remember.data.entity.WordEntity
import com.nootfond.remember.data.entity.WordProgressEntity
import com.nootfond.remember.data.entity.WordSource
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY word")
    fun observeWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM word_progress")
    fun observeProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query("SELECT COUNT(*) FROM words WHERE source = :source")
    suspend fun countBySource(source: WordSource): Int

    @Query("SELECT * FROM word_progress WHERE word_id = :wordId")
    suspend fun progress(wordId: Long): WordProgressEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWords(words: List<WordEntity>)

    @Upsert
    suspend fun upsertProgress(progress: WordProgressEntity)

    @Query("DELETE FROM word_progress")
    suspend fun clearAllProgress()

    @Query("UPDATE word_progress SET learned = 0, attempt_count = 0, correct_count = 0, wrong_count = 0, last_reviewed_at = NULL")
    suspend fun clearLearned()
}

