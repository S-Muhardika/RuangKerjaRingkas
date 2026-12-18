package com.ruangkerja.companion.data.sync

/**
 * Ukuran satu halaman saat menarik data dari server. Harus lebih kecil dari batas "Max rows" Data API Supabase
 * (bawaan 1000); bila pengaturan itu diturunkan di bawah angka ini, penarikan berhenti terlalu dini.
 */
internal const val PULL_PAGE_SIZE = 500

/** Jumlah baris maksimum dalam satu permintaan upsert, supaya sinkron pertama dengan data besar tidak menjadi satu permintaan raksasa. */
internal const val PUSH_CHUNK_SIZE = 200

/**
 * Menarik data halaman demi halaman sampai habis, lalu menyerahkan tiap halaman ke [onPage] sebelum halaman berikutnya diminta.
 *
 * Dibutuhkan karena Data API membatasi jumlah baris per permintaan. Tanpa paginasi, pengguna yang punya lebih banyak
 * baris daripada batas itu hanya menerima sebagian di perangkat baru, sedangkan penanda sinkron tetap maju sehingga
 * sisanya tidak pernah ditarik lagi (audit kesiapan skala 11 Des 2026, temuan S-1).
 *
 * Pemanggil WAJIB mengurutkan hasil secara tetap (di SyncSteps: `updated_at` naik, lalu kolom kunci). Dengan urutan itu,
 * baris yang berubah di perangkat lain selama penarikan berjalan jatuh di bagian akhir, bukan menggeser halaman
 * yang sudah dilewati. Satu baris yang sama bisa terambil dua kali bila baris lain disisipkan di depan; itu aman karena
 * penerapannya idempoten (upsert dan trigger LWW).
 *
 * Pengecualian dari [fetchPage] atau [onPage] diteruskan; penanda sinkron hanya maju bila seluruh langkah selesai,
 * jadi sinkron berikutnya mengulang dari penanda lama.
 *
 * @param fetchPage mengambil baris urutan [awal]..[akhir] (kedua ujung termasuk, dihitung dari 0).
 */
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
