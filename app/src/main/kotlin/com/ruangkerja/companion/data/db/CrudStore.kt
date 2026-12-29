package com.ruangkerja.companion.data.db

import kotlinx.coroutines.flow.MutableStateFlow

internal class CrudStore<T : Any>(
    val state: MutableStateFlow<List<T>>,
    private val idOf: (T) -> String,
    private val write: (List<T>) -> Boolean
) {
    fun insertReplacing(item: T) {
        val id = idOf(item)
        commit(state.value.filter { idOf(it) != id } + item)
    }

    fun append(item: T) {
        commit(state.value + item)
    }

    fun replace(item: T) {
        val id = idOf(item)
        commit(state.value.map { if (idOf(it) == id) item else it })
    }

    fun update(id: String, transform: (T) -> T) {
        commit(state.value.map { if (idOf(it) == id) transform(it) else it })
    }

    fun upsert(item: T, persist: Boolean = true) {
        val id = idOf(item)
        val exists = state.value.any { idOf(it) == id }
        val u = if (exists) state.value.map { if (idOf(it) == id) item else it } else state.value + item
        if (persist) commit(u) else state.value = u
    }

    fun remove(id: String) {
        commit(state.value.filter { idOf(it) != id })
    }

    fun replaceAll(list: List<T>) {
        commit(list)
    }

    fun clear() {
        state.value = emptyList()
        write(emptyList())
    }

    private fun commit(list: List<T>) {
        write(list)
        state.value = list
    }
}
