package com.nootfond.remember.data

import com.nootfond.remember.data.entity.WordEntity
import kotlin.random.Random

/** 一道题：一个英文单词 + 三个中文选项，只有一个正确。 */
data class ReviewQuestion(
    val wordId: Long,
    val word: String,
    val meaning: String,
    val options: List<String>,
) {
    val answerIndex: Int get() = options.indexOf(meaning)
}

/**
 * 一个词条按「；」拆成若干义项。
 *
 * 数据里保留完整释义，出题时只随机取其中一个，这样选项里不会出现一大串意思；
 * 以后做多义词专项，也是从这份义项上扩展。
 */
fun WordEntity.senses(): List<String> = meaning
    .split('；', ';')
    .map { it.trim() }
    .filter { it.isNotEmpty() }

/**
 * 出题：正确答案是目标词随机的一个义项，干扰项是别的词随机抽的义项。
 *
 * 三项文本必须互不相同，否则会出现两个「正确」答案。
 */
fun buildQuestion(
    target: WordEntity,
    pool: List<WordEntity>,
    random: Random,
): ReviewQuestion {
    val correct = target.senses().ifEmpty { listOf(target.meaning) }.random(random)

    val distractors = pool
        .asSequence()
        .filter { it.id != target.id }
        .flatMap { it.senses().asSequence() }
        .filter { it != correct }
        .distinct()
        .shuffled(random)
        .take(2)
        .toList()

    val options = (distractors + correct).shuffled(random)
    return ReviewQuestion(
        wordId = target.id,
        word = target.word,
        meaning = correct,
        options = options,
    )
}
