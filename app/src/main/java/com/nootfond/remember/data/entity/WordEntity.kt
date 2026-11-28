package com.nootfond.remember.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 词条来源。[BUILT_IN] 随应用发布，[IMPORTED] 来自词库文件，[USER] 是用户自己加的。
 * 三者在同一张表里，导入与用户加词走同一条写入路径。
 */
enum class WordSource {
    BUILT_IN,
    IMPORTED,
    USER,
}

/**
 * 一个词条。[meaning] 存完整中文意思，不是只放一个短标签，
 * 以后用户自己补意思时直接往这个字段写。
 */
@Entity(
    tableName = "words",
    indices = [
        Index(value = ["word", "source"], unique = true),
        Index(value = ["source"]),
    ],
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val meaning: String,
    val source: WordSource,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)
