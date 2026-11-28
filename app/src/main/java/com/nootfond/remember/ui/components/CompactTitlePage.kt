package com.nootfond.remember.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold

/**
 * 带卡片外分组小标题的一页。
 *
 * 按接入规范：这种页面用紧凑顶栏，不放大标题，分组小标题保留。
 * 用懒加载版本是为了让底部留白算进可滚动范围——范围是 0 时竖向拖动会漏给标签栏的左右分页。
 */
@Composable
fun CompactTitlePage(
    title: String,
    content: LazyListScope.() -> Unit,
) {
    MochiLazyCompactTitleScaffold(
        title = title,
        listState = rememberLazyListState(),
        content = content,
    )
}

/** 把几行内容包成一个分组项，避免每个分组各占一条。 */
fun LazyListScope.section(
    key: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    item(key = key) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MochiListDefaults.SectionSpacing),
            content = content,
        )
    }
}
