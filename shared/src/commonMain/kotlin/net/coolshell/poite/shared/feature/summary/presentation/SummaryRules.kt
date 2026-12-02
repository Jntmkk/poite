package net.coolshell.poite.shared.feature.summary.presentation

import net.coolshell.poite.shared.feature.summary.domain.VideoLibrary
import net.coolshell.poite.shared.feature.summary.domain.VideoSummary

data class PageResult<T>(val items: List<T>, val hasMore: Boolean)

fun <T> appendPage(current: List<T>, next: PageResult<T>, id: (T) -> String): List<T> {
    val known = current.map(id).toSet()
    return current + next.items.filter { id(it) !in known }
}

fun shouldCreateSingleVideoTask(pageCount: Int, selected: Set<Int>): Boolean =
    pageCount == 0 || (pageCount == 1 && selected.size == 1)

fun submissionError(pageCount: Int, selected: Set<Int>): String? = when {
    pageCount > 0 && selected.isEmpty() -> "至少选择一个分 P"
    else -> null
}
