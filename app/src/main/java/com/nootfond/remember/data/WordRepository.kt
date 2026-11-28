package com.nootfond.remember.data

import android.content.Context
import com.nootfond.remember.data.bank.BuiltInBank
import com.nootfond.remember.data.dao.WordDao
import com.nootfond.remember.data.entity.WordEntity
import com.nootfond.remember.data.entity.WordProgressEntity
import com.nootfond.remember.data.entity.WordSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

/** 词表与进度的一次完整快照。 */
data class LibraryContent(
    val words: List<WordEntity>,
    val progress: List<WordProgressEntity>,
)

class WordRepository(
    private val context: Context,
    private val dao: WordDao,
) {
    /**
     * 词表和进度一起发，避免两个独立 Flow 先后到达时，
     * 界面先把「进度还没加载」当成「一个词都没背过」。
     */
    val content: Flow<LibraryContent> = combine(dao.observeWords(), dao.observeProgress()) { words, progress ->
        LibraryContent(words = words, progress = progress)
    }

    /** 内置词库只导一次；用户导入的词和内置的互不影响，各自按来源判断。 */
    suspend fun ensureBuiltInBank() = withContext(Dispatchers.IO) {
        if (dao.countBySource(WordSource.BUILT_IN) == 0) {
            dao.insertWords(BuiltInBank.read(context))
        }
    }

    suspend fun recordAnswer(wordId: Long, correct: Boolean) = withContext(Dispatchers.IO) {
        val current = dao.progress(wordId) ?: WordProgressEntity(wordId = wordId)
        dao.upsertProgress(
            current.copy(
                learned = current.learned || correct,
                attemptCount = current.attemptCount + 1,
                correctCount = current.correctCount + if (correct) 1 else 0,
                wrongCount = current.wrongCount + if (correct) 0 else 1,
                lastReviewedAt = System.currentTimeMillis(),
            ),
        )
    }

    /** 把每个词重新变成「没背过」，词库不动。 */
    suspend fun resetLearned() = withContext(Dispatchers.IO) {
        dao.clearLearned()
    }

    /** 连同作答次数一起清空，等于从没背过。 */
    suspend fun clearProgress() = withContext(Dispatchers.IO) {
        dao.clearAllProgress()
    }
}
