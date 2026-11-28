package com.nootfond.remember.data.bank

import android.content.Context
import com.nootfond.remember.data.entity.WordEntity
import com.nootfond.remember.data.entity.WordSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * 内置词库只在首次启动导入一次，之后词表就是普通数据，不再依赖 assets。
 * 格式见 assets/bank/cet46.json：`{ "words": [{ "word": ..., "meaning": ... }] }`。
 */
object BuiltInBank {
    private const val AssetPath = "bank/cet46.json"

    suspend fun read(context: Context): List<WordEntity> = withContext(Dispatchers.IO) {
        val raw = context.assets.open(AssetPath).bufferedReader().use { it.readText() }
        val words = JSONObject(raw).getJSONArray("words")
        buildList(words.length()) {
            for (index in 0 until words.length()) {
                val entry = words.getJSONObject(index)
                add(
                    WordEntity(
                        word = entry.getString("word"),
                        meaning = entry.getString("meaning"),
                        source = WordSource.BUILT_IN,
                    ),
                )
            }
        }
    }
}
