package com.ruangkerja.companion.data.sync

internal const val PULL_PAGE_SIZE = 500

internal const val PUSH_CHUNK_SIZE = 200

internal suspend fun <T> forEachPage(
    pageSize: Int = PULL_PAGE_SIZE,
    fetchPage: suspend (awal: Long, akhir: Long) -> List<T>,
    onPage: suspend (List<T>) -> Unit
) {
    require(pageSize > 0) { "pageSize harus positif" }
    var awal = 0L
    while (true) {
        val page = fetchPage(awal, awal + pageSize - 1)
        if (page.isNotEmpty()) onPage(page)
        if (page.size < pageSize) return
        awal += pageSize
    }
}
