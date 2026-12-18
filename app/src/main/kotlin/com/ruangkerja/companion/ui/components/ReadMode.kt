package com.ruangkerja.companion.ui.components

// [BARU, 15 Des — mode baca Materi dan Draf] Satu tempat untuk aturan "kapan editor dibuka dalam
// mode baca": materi atau draf yang SUDAH ada isinya dibuka untuk dibaca (tanpa papan ketik, tanpa
// toolbar); yang masih kosong (baru dibuat) langsung masuk mode edit karena tidak ada yang bisa dibaca.
// Dipakai NotebookEditorScreen (Materi) dan DraftEditorOverlay (Draf).
internal fun opensInReadMode(content: String): Boolean = content.isNotBlank()
