package com.nootfond.remember.feature.review

import androidx.compose.runtime.saveable.listSaver
import com.nootfond.remember.data.ReviewQuestion

/** 一局答题的状态：队列、当前题、选中的项。整份可保存，转屏不换题。 */
internal data class ReviewSession(
    val started: Boolean,
    val queue: List<Long>,
    val question: ReviewQuestion?,
    val picked: Int?,
) {
    companion object {
        val Saver = listSaver<ReviewSession, Any>(
            save = { session ->
                listOf(
                    session.started,
                    ArrayList(session.queue),
                    session.question?.wordId ?: -1L,
                    session.question?.word.orEmpty(),
                    session.question?.meaning.orEmpty(),
                    ArrayList(session.question?.options.orEmpty()),
                    session.picked ?: -1,
                )
            },
            restore = { saved ->
                val wordId = saved[2] as Long
                ReviewSession(
                    started = saved[0] as Boolean,
                    queue = (saved[1] as ArrayList<*>).map { it as Long },
                    question = if (wordId < 0) {
                        null
                    } else {
                        ReviewQuestion(
                            wordId = wordId,
                            word = saved[3] as String,
                            meaning = saved[4] as String,
                            options = (saved[5] as ArrayList<*>).map { it as String },
                        )
                    },
                    picked = (saved[6] as Int).takeIf { it >= 0 },
                )
            },
        )
    }
}
