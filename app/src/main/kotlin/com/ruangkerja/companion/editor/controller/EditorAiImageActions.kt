package com.ruangkerja.companion.editor.controller

import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.network.AiPrompts

/**
 * [PECAH, 23 Nov — Kelompok B audit SOLID, item #2] Logic "ambil teks blok yang lagi fokus" +
 * "tulis balik hasil (AI atau gambar) ke blok itu" — TADINYA inline di dalam closure
 * applyAIAction()/imagePicker di NotebookEditor.kt (ui/components), dipisah ke sini murni biar
 * NotebookEditor fokus ke WIRING Compose (state `aiLoading`/Toast/`scope.launch`), bukan lagi
 * juga megang detail "baca/tulis isi blok yang dualitas Block.Text(NativeTextState)/
 * Block.Quote(RichTextState)" tiap kali dibutuhkan (SRP — salah satu dari 5 hal yang nyampur di
 * NotebookEditor.kt menurut audit SOLID 21 Nov, "derivasi status toolbar aktif" yang MIRIP-MIRIP
 * tapi BEDA kasus SENGAJA TIDAK ikut dipindah ronde ini — itu baca status FORMAT per-karakter yang
 * harus reaktif tiap frame drag seleksi, beda sifat dari baca/tulis ISI blok di sini yang cuma
 * sekali jalan per aksi, dan NotebookEditor.kt sendiri sudah punya catatan panjang soal betapa
 * sensitifnya bagian toolbar itu ke masalah performa — tidak disentuh ronde ini).
 *
 * Isi/urutan logic DISALIN APA ADANYA dari NotebookEditor.kt, nol ubahan perilaku — termasuk pola
 * penting "ambil blok fokus SEKALI SAJA sebelum suspend (lihat applyAIAction lama), pakai
 * referensi [Block] yang SAMA buat nulis balik setelah suspend selesai", supaya hasil AI tetap
 * nempel ke blok yang BENAR biarpun user sempat pindah fokus ke blok lain selama nunggu AI
 * membalas — bukan dicari ulang lewat blockManager.focusedBlock() yang kedua kalinya (yang bisa
 * saja sudah menunjuk ke blok yang berbeda).
 *
 * BUKAN kelas (nol state yang perlu disimpan di sini) — cukup top-level fun biasa, non-Compose,
 * nerima [BlockManager]/[Block] + parameter polos, persis seperti arah audit ("fungsi/class biasa
 * yang nerima BlockManager+callback").
 *
 * [FIX, 23 Nov — gagal compile kedua, laporan William] Percobaan pertama ketiga fungsi di bawah
 * ini `fun` polos (= public secara default) — GAGAL compile beneran di AndroidIDE William: "public
 * function exposes its internal return type/parameter type 'Block'/'BlockManager'". `Block`
 * (editor/core/Block.kt) dan `BlockManager` (file ini juga) itu `internal sealed class`/
 * `internal class` — Kotlin MEMANG melarang deklarasi `public` (fungsi/properti) menyebutkan tipe
 * yang visibility-nya LEBIH TERTUTUP (`internal`) di signature-nya (parameter ATAU return type),
 * karena kalau dibolehkan, modul LAIN yang suatu saat depend ke modul ini bisa "lihat" nama fungsi
 * publik ini tapi nggak pernah bisa benar-benar pakai (tipe parameternya nggak keliatan dari luar
 * modul) — Kotlin compiler menolak duluan daripada ngebiarin API yang nggak konsisten kayak gitu.
 * Ini KELAS KESALAHAN YANG SAMA (visibility level ketinggalan pas pindah ke file/permukaan baru)
 * kayak fix JsonFileStore.kt 22 Nov kemarin, tapi ATURAN KOTLIN YANG BEDA (itu soal fungsi
 * `inline` akses properti `private`; ini soal deklarasi `public` menyebut tipe `internal`).
 * Diperbaiki: ketiga fungsi di bawah jadi `internal fun` (bukan `fun` polos) — `internal` cukup
 * (dipanggil cuma dari NotebookEditor.kt dalam modul/app yang sama), dan `internal` sejalan
 * sempurna dengan visibility `Block`/`BlockManager` yang disentuhnya, jadi nggak ada lagi
 * ketimpangan level. `internal` DI KOTLIN BERLAKU SE-MODUL (bukan se-package) — jadi
 * NotebookEditor.kt di package `ui.components` (beda dari `editor.controller` di sini) tetap bisa
 * memanggilnya tanpa masalah, satu modul `app` yang sama.
 */

/** Teks yang dikirim ke AI beserta tempatnya di blok. [start]..[end] adalah rentang di teks polos blok. */
internal class AiSource(val block: Block, val text: String, val start: Int, val end: Int, val hasSelection: Boolean)

/** Batas karakter satu PERMINTAAN AI (sama dengan yang dipakai AiPrompts). Teks yang lebih panjang dipecah per bagian. */
internal const val AI_ACTION_MAX_CHARS = AiPrompts.TEXT_ACTION_MAX_CHARS

/**
 * [BARU, 21 Des — v2.2.144] Batas total teks untuk satu aksi AI (selain Lanjutkan). Teks dipecah menjadi bagian
 * sepanjang [AI_ACTION_MAX_CHARS], jadi 30000 karakter = paling banyak 3 permintaan. Tiap permintaan memakai satu jatah
 * harian akun (batas 60 per hari), maka angka ini sengaja tidak lebih besar.
 */
internal const val AI_ACTION_TOTAL_MAX_CHARS = 30_000

/** [BARU, 21 Des — v2.2.144] Konteks yang dikirim untuk Lanjutkan: karakter TERAKHIR sebelum akhir sumber. */
internal const val AI_CONTINUE_CONTEXT_CHARS = 6000

/**
 * [UBAH, 20 Des — v2.2.142] Ambil sumber untuk aksi AI dari blok yang fokus: TEKS YANG DITANDAI bila ada; bila tidak
 * ada tanda, seluruh blok. Khusus "continue" memakai paling banyak [AI_CONTINUE_CONTEXT_CHARS] karakter TERAKHIR sebagai
 * konteks (lanjutan bergantung pada ujung tulisan). null bila tidak ada blok teks yang fokus atau isinya kosong.
 * Blok Tabel tidak didukung.
 */
internal fun focusedAiSource(blockManager: BlockManager, action: String): AiSource? {
    val focused = blockManager.focusedBlock() ?: return null
    when (focused) {
        is Block.Text -> {
            val state = focused.nativeState
            val full = state.text
            val a = minOf(state.selectionStart, state.selectionEnd).coerceIn(0, full.length)
            val b = maxOf(state.selectionStart, state.selectionEnd).coerceIn(0, full.length)
            val selected = if (b > a) full.substring(a, b) else ""
            val hasSelection = selected.isNotBlank()
            var start = if (hasSelection) a else 0
            val end = if (hasSelection) b else full.length
            if (end - start <= 0 || full.substring(start, end).isBlank()) return null
            if (action == "continue" && end - start > AI_CONTINUE_CONTEXT_CHARS) start = end - AI_CONTINUE_CONTEXT_CHARS
            return AiSource(focused, full.substring(start, end), start, end, hasSelection)
        }
        is Block.Quote -> {
            val markdown = focused.state.toMarkdown()
            if (markdown.isBlank()) return null
            val start = if (action == "continue" && markdown.length > AI_CONTINUE_CONTEXT_CHARS) markdown.length - AI_CONTINUE_CONTEXT_CHARS else 0
            return AiSource(focused, markdown.substring(start), start, markdown.length, false)
        }
        else -> return null
    }
}

/**
 * Tulis hasil AI balik ke blok asalnya (referensi [AiSource.block] diambil SEBELUM suspend, jadi hasil tetap
 * menempel ke blok yang benar walau fokus berpindah). Aksi "continue" MENAMBAH hasil setelah teks sumber
 * (teks asli tetap utuh); aksi lain mengganti HANYA bagian sumber (teks yang ditandai, atau seluruh blok bila tidak
 * ada tanda). Mengembalikan false bila teks sumber sudah berubah selama AI bekerja dan tempatnya tidak ditemukan
 * lagi: hasil tidak diterapkan supaya tidak menimpa teks yang salah.
 */
internal fun writeAiResultToBlock(source: AiSource, action: String, result: String): Boolean {
    val isContinue = action == "continue"
    when (val block = source.block) {
        is Block.Text -> {
            val state = block.nativeState
            val full = state.text
            var start = source.start
            if (!(start >= 0 && start + source.text.length <= full.length && full.regionMatches(start, source.text, 0, source.text.length))) {
                start = full.indexOf(source.text)
                if (start < 0) return false
            }
            val end = start + source.text.length
            if (isContinue) {
                val tail = if (end < full.length && full[end] != '\n') "\n\n" else ""
                state.replaceRange(end, end, "\n\n" + result.trim() + tail)
            } else {
                state.replaceRange(start, end, result)
            }
            return true
        }
        is Block.Quote -> {
            val markdown = block.state.toMarkdown()
            block.state.setMarkdown(if (isContinue) markdown.trimEnd() + "\n\n" + result.trim() else result)
            return true
        }
        else -> return false
    }
}

/**
 * Sisipkan markdown gambar `![]($path)` di akhir blok yang lagi fokus — APA ADANYA dari badan
 * `imagePicker` lama di NotebookEditor.kt (termasuk pemanggilan `.toMarkdown()` pada
 * `Block.Text.nativeState`, bukan `.text` — beda dari [focusedBlockSourceText] di atas, tapi itu
 * memang perilaku ASLI yang disalin apa adanya, bukan salah ketik yang "diperbaiki" di sini).
 */
internal fun appendImageMarkdownToFocusedBlock(blockManager: BlockManager, path: String) {
    when (val focused = blockManager.focusedBlock()) {
        is Block.Text -> focused.nativeState.setMarkdown(focused.nativeState.toMarkdown().trimEnd() + "\n\n![]($path)\n")
        is Block.Quote -> focused.state.setMarkdown(focused.state.toMarkdown().trimEnd() + "\n\n![]($path)\n")
        else -> {}
    }
}
