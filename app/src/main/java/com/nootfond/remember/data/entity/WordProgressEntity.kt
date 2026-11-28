package com.nootfond.remember.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * 一个词的学习进度，和词条分表，之后加复习算法不用动词表。
 *
 * [learned] 只由答对置为 true：答错把该词排回队尾，记一次 [wrongCount]。
 */
@Entity(
    tableName = "word_progress",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class WordProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "word_id") val wordId: Long,
    val learned: Boolean = false,
    @ColumnInfo(name = "attempt_count") val attemptCount: Int = 0,
    @ColumnInfo(name = "correct_count") val correctCount: Int = 0,
    @ColumnInfo(name = "wrong_count") val wrongCount: Int = 0,
    @ColumnInfo(name = "last_reviewed_at") val lastReviewedAt: Long? = null,
)
