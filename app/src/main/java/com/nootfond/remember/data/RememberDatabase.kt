package com.nootfond.remember.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.nootfond.remember.data.dao.WordDao
import com.nootfond.remember.data.entity.WordEntity
import com.nootfond.remember.data.entity.WordProgressEntity
import com.nootfond.remember.data.entity.WordSource

/** [WordSource] 按名字存成文本，加新来源时旧库里已有的行不受影响。 */
class WordConverters {
    @TypeConverter
    fun toSource(value: String): WordSource = WordSource.valueOf(value)

    @TypeConverter
    fun fromSource(source: WordSource): String = source.name
}

@Database(
    entities = [WordEntity::class, WordProgressEntity::class],
    version = 1,
)
@TypeConverters(WordConverters::class)
abstract class RememberDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        fun build(context: Context): RememberDatabase = Room
            .databaseBuilder(context.applicationContext, RememberDatabase::class.java, "remember.db")
            .build()
    }
}
