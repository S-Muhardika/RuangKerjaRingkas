package com.ruangkerja.companion.editor.controller

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import com.mohamedrejeb.richeditor.model.RichTextState
import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.editor.core.BlockId
import com.ruangkerja.companion.editor.core.BlockType
import com.ruangkerja.companion.editor.core.LOCAL_IMAGE_LINE
import com.ruangkerja.companion.editor.core.moveFirstParagraphAbove
import com.ruangkerja.companion.editor.core.moveLastParagraphBelow
import com.ruangkerja.companion.editor.core.normalizeSlots
import com.ruangkerja.companion.editor.core.splitMarkdownAtCursor
import com.ruangkerja.companion.editor.core.NativeTextState
import com.ruangkerja.companion.editor.core.newId
import com.ruangkerja.companion.ui.components.buildTableMarkdown
import com.ruangkerja.companion.ui.components.parseTableLines
import com.ruangkerja.companion.util.isQuoteLine
import com.ruangkerja.companion.util.isTableRow
import com.ruangkerja.companion.util.isTableSeparator

// ── Layer 2 (RKR Editor Engine) — Fase 1 migrasi arsitektur "jalan tengah" (LAMA, udah kelar).
//
// ── [PEROMBAKAN BESAR — mesin native] Block.Text pindah dari RichTextState ke NativeTextState
// (lihat editor/core/NativeTextState.kt untuk alasan lengkap: drag-seleksi EditText native
// jauh lebih mulus dibanding VisualTransformation RichTextState yang di-rebuild tiap
// perubahan). Block.Quote TETAP RichTextState sesi ini (scope sengaja dibatasin). Konsekuensi
// paling gede: `focusedTextBlock()` yang DULU balikin `Pair<Int, RichTextState>` (asumsi
// SEMUA blok teks punya RichTextState) UDAH GAK BISA dipertahankan bentuknya — sekarang
// dipecah jadi `focusedTextBlockIndex(): Int?` (posisi doang) + `focusedBlock(): Block?`
// (blok-nya, biar pemanggil pattern-match sendiri Text/Quote-nya). Semua method yang dulu
// nyentuh RichTextState buat Text (insertQuoteAtCursor, updateBlockContent, convertBlockType,
// removeAndMergeAdjacentText) ditulis ulang buat cabang dua jalur.
//
// KEHILANGAN SEMENTARA yang SADAR & SENGAJA: slash-command ("/" popup) itu fitur BAWAAN
// RichTextState (Trigger/TriggerQuery) — EditText native GAK PUNYA ekuivalennya, dan
// nge-bangun ulang deteksi "/" dari nol itu scope TERPISAH yang belum digarap sesi ini.
// Toolbar TETAP jalan penuh (itu jalur utama insert Tabel/Kotak Contoh/format) — cuma
// shortcut "/" di tengah ngetik yang sementara nonaktif buat Block.Text. ──
internal class BlockManager(
    val blocks: SnapshotStateList<Block>,
    private val focusedBlockIndexState: MutableIntState
) {
    private var focusedBlockIndex: Int
        get() = focusedBlockIndexState.intValue
        set(value) { focusedBlockIndexState.intValue = value }

    private fun isTextBearing(b: Block?): Boolean = b is Block.Text || b is Block.Quote

    /** Index blok "teks" (Text ATAU Quote) terdekat dari posisi fokus sekarang — cari di index
     * fokus dulu, kalau bukan mundur cari ke atas, fallback blok teks TERAKHIR di dokumen.
     * Dipisah dari state-nya sendiri (beda dari sebelum ini) karena Text & Quote sekarang
     * punya TIPE STATE BEDA (NativeTextState vs RichTextState) — pemanggil yang pattern-match. */
    fun focusedTextBlockIndex(): Int? {
        if (isTextBearing(blocks.getOrNull(focusedBlockIndex))) return focusedBlockIndex
        for (i in focusedBlockIndex downTo 0) {
            if (isTextBearing(blocks.getOrNull(i))) return i
        }
        val idx = blocks.indexOfLast { isTextBearing(it) }
        return if (idx == -1) null else idx
    }

    fun focusedBlock(): Block? = focusedTextBlockIndex()?.let { blocks.getOrNull(it) }

    /** Blok teks TERAKHIR di dokumen — dipake buat "tap area kosong di bawah konten = fokus
     * ke akhir dokumen", niru konsep klik di bawah baris terakhir ala Word. */
    fun lastTextBlockIndex(): Int? {
        val idx = blocks.indexOfLast { isTextBearing(it) }
        return if (idx == -1) null else idx
    }

    // [FIX13] applyHeadingShortcut() (pemecah blok buat shortcut ngetik "# "+spasi) DIHAPUS —
    // fitur shortcut-ketik-otomatis ditunda dulu (lihat diskusi sesi ini), heading SEKARANG
    // cukup lewat toggleHeadingAtLine() di NativeTextState langsung (dipanggil dari
    // CommandDispatcher, gak butuh BlockManager buat kasus ini — satu baris = satu marker,
    // gak perlu mecah blok apa pun).

    fun defaultTableRows(): SnapshotStateList<SnapshotStateList<String>> = mutableStateListOf(
        mutableStateListOf("Kolom 1", "Kolom 2"),
        mutableStateListOf("isi", "isi")
    )

    /** Blok yang baru disisipkan atau dipindah, supaya layar menggulir ke sana. */
    var revealId: BlockId? by mutableStateOf(null)

    /**
     * [UBAH, v2.2.164] Sisipkan [block] di posisi kursor: blok teks yang fokus dibelah pada batas baris, sehingga
     * tabel/gambar/kotak contoh bisa berada DI ANTARA dua paragraf. Bila yang fokus bukan blok teks, disisipkan
     * sesudahnya. Fokus pindah ke blok teks setelah [block].
     */
    private fun insertBlockAtCursor(block: Block) {
        val idx = focusedBlockIndex.coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
        val target = blocks.getOrNull(idx)
        if (target is Block.Text) {
            val state = target.nativeState
            val markdown = state.toMarkdown()
            val pieces = splitMarkdownAtCursor(state.text, maxOf(state.selectionStart, state.selectionEnd), markdown)
            when {
                pieces.before.isEmpty() && pieces.after == markdown -> {
                    state.moveCursor(0)
                    blocks.add(idx, block)
                }
                pieces.after.isEmpty() && pieces.before == markdown -> blocks.add(idx + 1, block)
                else -> {
                    // Blok baru (bukan mengubah yang lama) supaya EditText dibuat ulang dengan gaya yang benar.
                    val tail = textBlock(pieces.after)
                    tail.nativeState.moveCursor(0)
                    blocks[idx] = textBlock(pieces.before)
                    blocks.add(idx + 1, block)
                    blocks.add(idx + 2, tail)
                }
            }
        } else {
            blocks.add((idx + 1).coerceAtMost(blocks.size), block)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = (blocks.indexOf(block) + 1).coerceIn(0, blocks.size - 1)
    }

    fun insertTableAtCursor() {
        val table = Block.Table(newId(), defaultTableRows())
        insertBlockAtCursor(table)
        revealId = table.id
    }

    fun insertImageAtCursor(path: String) {
        val image = Block.Image(newId(), "", path)
        insertBlockAtCursor(image)
        revealId = image.id
    }

    /** Sisip kotak "Contoh" (blockquote) di posisi kursor. Kalau ada teks TERPILIH di blok sumber (Text ATAU Quote),
     * teks itu DIPINDAH ke Kotak Contoh — dua jalur terpisah karena tipe state sumbernya beda. */
    fun insertQuoteAtCursor() {
        val idx = focusedBlockIndex.coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
        val source = blocks.getOrNull(idx)
        var selectedText: String? = null
        if (source is Block.Text) {
            val state = source.nativeState
            val lo = minOf(state.selectionStart, state.selectionEnd)
            val hi = maxOf(state.selectionStart, state.selectionEnd)
            if (lo != hi) {
                selectedText = state.text.substring(lo, hi)
                state.replaceRange(lo, hi, "")
                val fresh = textBlock(state.toMarkdown())
                fresh.nativeState.moveCursor(lo)
                blocks[idx] = fresh
            }
        } else if (source is Block.Quote) {
            val sel = source.state.selection
            if (!sel.collapsed) {
                selectedText = source.state.annotatedString.text.substring(sel.min, sel.max)
                source.state.removeTextRange(sel)
            }
        }
        val qState = RichTextState()
        qState.setMarkdown(selectedText ?: "Contoh: ")
        // Fokus jatuh ke blok SETELAH Kotak Contoh (lihat insertBlockAtCursor) — perbaikan lama, fokus ke blok
        // yang baru dibuat memicu LaunchedEffect sebelum tata letak stabil.
        insertBlockAtCursor(Block.Quote(newId(), qState))
    }

    fun removeTableBlock(idx: Int) = removeAndMergeAdjacentText(idx)
    fun removeQuoteBlock(idx: Int) = removeAndMergeAdjacentText(idx)
    fun removeImageBlock(image: Block.Image) {
        val idx = blocks.indexOf(image)
        if (idx != -1) removeAndMergeAdjacentText(idx)
    }

    /** Naikkan/turunkan gambar satu paragraf; bila di sebelahnya kosong, lompati tabel/kotak/gambar di seberangnya. */
    fun moveImage(image: Block.Image, up: Boolean) {
        val idx = blocks.indexOf(image)
        if (idx == -1) return
        val nearIdx = if (up) idx - 1 else idx + 1
        val farIdx = if (up) idx + 1 else idx - 1
        val near = blocks.getOrNull(nearIdx) as? Block.Text ?: return
        val nearMarkdown = near.nativeState.toMarkdown()
        if (nearMarkdown.isNotBlank()) {
            val farMarkdown = (blocks.getOrNull(farIdx) as? Block.Text)?.nativeState?.toMarkdown() ?: return
            val pieces = if (up) moveLastParagraphBelow(nearMarkdown, farMarkdown)
                else moveFirstParagraphAbove(farMarkdown, nearMarkdown)
            pieces ?: return
            blocks[idx - 1] = textBlock(pieces.before)
            blocks[idx + 1] = textBlock(pieces.after)
        } else {
            val target = if (up) idx - 2 else idx + 2
            if (target < 0 || target >= blocks.size) return
            blocks.removeAt(idx)
            blocks.add(target, image)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = (blocks.indexOf(image) + 1).coerceIn(0, blocks.size - 1)
        revealId = image.id
    }

    // ── [Migrasi Cascade Fase 1] 5 method — niru vocabulary operasi struktural EditorAction
    // Cascade. BELUM ada trigger UI buat kelimanya. ──

    fun insertBlock(type: BlockType, atIndex: Int? = null) {
        val insertAt = (atIndex ?: (focusedTextBlockIndex()?.let { it + 1 } ?: blocks.size))
            .coerceIn(0, blocks.size)
        val newBlock: Block = when (type) {
            BlockType.Text -> textBlock("")
            BlockType.Quote -> quoteBlock("")
            BlockType.Table -> Block.Table(newId(), defaultTableRows())
            // Gambar butuh berkas; disisipkan lewat insertImageAtCursor().
            BlockType.Image -> return
        }
        blocks.add(insertAt, newBlock)
    }

    fun deleteBlock(id: BlockId) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index == -1 || blocks.size <= 1) return
        blocks.removeAt(index)
        if (focusedBlockIndex >= blocks.size) focusedBlockIndex = blocks.size - 1
    }

    /** Ganti isi teks blok Text/Quote by id — dua jalur, tipe state beda. */
    fun updateBlockContent(id: BlockId, text: String) {
        when (val b = blocks.find { it.id == id }) {
            is Block.Text -> b.nativeState.setMarkdown(text)
            is Block.Quote -> b.state.setMarkdown(text)
            else -> {}
        }
    }

    /** Ganti tipe satu blok. CATATAN: beda dari sebelum perombakan native — dulu instance
     * RichTextState yang SAMA dipindah ke Block baru (cursor/histori ikut persis). Sekarang
     * Text↔Quote pindah MESIN (NativeTextState↔RichTextState), jadi cuma TEKS-nya yang
     * dipindah, cursor/seleksi reset ke akhir teks. Belum ada trigger UI buat ini, jadi belum
     * kerasa dampaknya ke pemakaian nyata. */
    fun convertBlockType(id: BlockId, newType: BlockType) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index == -1) return
        val current = blocks[index]
        val converted: Block = when {
            current is Block.Text && newType == BlockType.Quote -> {
                val q = RichTextState(); q.setMarkdown(current.nativeState.toMarkdown())
                Block.Quote(current.id, q)
            }
            current is Block.Quote && newType == BlockType.Text ->
                Block.Text(current.id, NativeTextState(current.state.toMarkdown()))
            else -> return
        }
        blocks[index] = converted
    }

    fun moveBlock(id: BlockId, toIndex: Int) {
        val fromIndex = blocks.indexOfFirst { it.id == id }
        if (fromIndex == -1) return
        val target = toIndex.coerceIn(0, blocks.size - 1)
        if (fromIndex == target) return
        val moved = blocks.removeAt(fromIndex)
        blocks.add(target, moved)
        if (focusedBlockIndex == fromIndex) focusedBlockIndex = target
    }

    private fun removeAndMergeAdjacentText(idx: Int) {
        val before = blocks.getOrNull(idx - 1) as? Block.Text
        val after = blocks.getOrNull(idx + 1) as? Block.Text
        if (before != null && after != null) {
            val first = before.nativeState.toMarkdown()
            val second = after.nativeState.toMarkdown()
            when {
                second.isBlank() -> {
                    blocks.removeAt(idx + 1); blocks.removeAt(idx)
                }
                first.isBlank() -> {
                    after.nativeState.moveCursor(0)
                    blocks.removeAt(idx); blocks.removeAt(idx - 1)
                }
                else -> {
                    val merged = textBlock("$first\n\n$second")
                    merged.nativeState.moveCursor(NativeTextState(first).text.length)
                    blocks.removeAt(idx + 1); blocks.removeAt(idx); blocks.removeAt(idx - 1)
                    blocks.add(idx - 1, merged)
                }
            }
            focusedBlockIndex = idx - 1
        } else {
            blocks.removeAt(idx)
            focusedBlockIndex = (idx - 1).coerceAtLeast(0)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = focusedBlockIndex.coerceIn(0, blocks.size - 1)
    }
}

/** Lihat [normalizeSlots]. Dipanggil saat catatan dibuka, sesudah urungkan/ulangi, dan sesudah tiap ubahan blok. */
internal fun normalizeBlocks(blocks: MutableList<Block>) = normalizeSlots(
    blocks,
    isText = { it is Block.Text },
    isBlankText = { it is Block.Text && it.nativeState.toMarkdown().isBlank() },
    newText = { textBlock("") }
)

internal fun textBlock(markdown: String): Block.Text = Block.Text(newId(), NativeTextState(markdown))

internal fun quoteBlock(markdown: String): Block.Quote {
    val state = RichTextState()
    state.setMarkdown(markdown)
    return Block.Quote(newId(), state)
}

/** [PEROMBAKAN BESAR — mesin native] Alasan awal angka ini kecil (500) itu ngirit ukuran
 * RichTextState per instance (VisualTransformation-nya mahal buat teks gede — akar masalah
 * "berat pas drag" & magnifier garbled). Block.Text SEKARANG NativeTextState (EditText asli),
 * gak punya biaya sejenis itu — jadi gak ada alasan kuat motong-motong paragraf pendek lagi.
 * Dinaikin jauh (4000) — TETAP ada, bukan dihapus mekanismenya, buat jaga-jaga kasus ekstrem
 * (satu paragraf sepanjang berhalaman-halaman ke-paste sekaligus), tapi buat pemakaian normal
 * efeknya: paragraf-paragraf nyambung jadi SATU blok kayak sebelum v86, seleksi lintas-paragraf
 * balik alami — plus BONUS nutup celah "cuma bisa select satu baris" yang sempet muncul waktu
 * blok kepotong kekecilan.
 *
 * [v95, FIX REGRESI] Heading (#/##/###) DULU (v87) SELALU jadi batas blok tersendiri —
 * alasannya SAMA kayak paragraf pendek di atas (ngirit ukuran RichTextState), tapi gak pernah
 * dicabut pas mesinnya pindah ke native. Efeknya: tiap heading jadi EditText SENDIRI, dan
 * seleksi gak bisa nyebrang dari satu heading ke heading lain / ke paragraf sekitarnya —
 * PERSIS masalah "cuma bisa select satu baris" yang sama, cuma manifest di heading. SEKARANG
 * heading numpuk kayak baris biasa, kena threshold yang SAMA kayak paragraf — rendering
 * visualnya (bold/besar/warna) TIDAK kepengaruh, itu dihitung ulang dari isi teks tiap kali
 * (lihat NativeLiveStyle.kt), gak peduli di blok mana dia berakhir. Tabel & Kotak Contoh TETAP
 * jadi batas blok tersendiri (alasan beda: itu emang UI/struktur yang beda total, bukan soal
 * ukuran/performa). */
private const val PARAGRAPH_SPLIT_THRESHOLD = 60_000
// [UBAH, 20 Des — v2.2.141, laporan William: seleksi teks berhenti di "batas tak terlihat".] Angka 4000 di atas
// membuat teks 29 ribu karakter terpecah jadi 8 EditText terpisah saat dibuka; seleksi (long-press/drag) tidak bisa
// menyeberang antar EditText, jadi tertahan tiap ±4000 karakter (batas blok persis di awal "TINGKAT 67" pada
// tangkapan layarnya). Dinaikkan ke 60.000 supaya dokumen panjang normal tetap SATU blok. Mekanisme pemecahan tetap
// ada sebagai pengaman: applyLiveSpans() memindai seluruh isi blok tiap ketukan, jadi biayanya naik sebanding panjang
// blok. Belum diukur di perangkat; bila mengetik di dokumen panjang terasa berat, turunkan angka ini.

/** Pecah teks markdown mentah jadi urutan blok Teks/Quote/Tabel/Gambar. Round-trip aman ke [blocksToText]. */
internal fun parseBlocks(text: String): List<Block> {
    val lines = text.split("\n")
    val blocks = mutableListOf<Block>()
    val textLines = mutableListOf<String>()
    var pendingBlankLine = false
    var inCodeFence = false
    fun flushText() {
        pendingBlankLine = false
        if (textLines.isEmpty()) return
        blocks.add(textBlock(textLines.joinToString("\n")))
        textLines.clear()
    }
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        if (isTableRow(line) && i + 1 < lines.size && isTableSeparator(lines[i + 1])) {
            flushText()
            val tableLines = mutableListOf(line, lines[i + 1])
            var j = i + 2
            while (j < lines.size && isTableRow(lines[j])) { tableLines.add(lines[j]); j++ }
            val rows = parseTableLines(tableLines)
            blocks.add(Block.Table(newId(), rows.map { r -> r.toMutableStateList() }.toMutableStateList()))
            i = j
        } else if (isQuoteLine(line)) {
            flushText()
            val quoteLines = mutableListOf(stripQuotePrefix(line))
            var j = i + 1
            while (j < lines.size && isQuoteLine(lines[j])) { quoteLines.add(stripQuotePrefix(lines[j])); j++ }
            // [FIX, 20 Nov — laporan William: satu Materi tertentu force-close PAS DIBUKA.]
            // Nggak kebawa reproduce dari sisi toolbar manual (insertQuoteAtCursor() SELALU
            // mulai dari placeholder pendek "Contoh: " — lihat catatan Block.kt "Kotak Contoh
            // jauh lebih jarang & pendek"), tapi Materi yang crash itu hasil IMPOR URL, isinya
            // ADA baris blockquote ("> ...") panjang & bebas (kutipan langsung dari artikel
            // sumber). quoteBlock() di bawah manggil RichTextState.setMarkdown() —
            // DEPENDENSI PIHAK LUAR (com.mohamedrejeb.richeditor) yang source-nya gak ada di
            // project ini buat diaudit baris-per-baris. Semua parsing teks LAIN di alur buka-
            // materi (MarkdownStyleCodec.kt/NativeTextState.kt, punya kita sendiri) udah
            // disimulasikan terpisah terhadap isi Materi yang dilaporin crash — AMAN, nggak
            // ada exception. Blockquote panjang hasil impor bebas lewat API luar ini SATU-
            // SATUNYA titik di seluruh alur yang belum pernah "teruji" (selama ini cuma
            // kebagian isi pendek/terkontrol dari toolbar). BELUM ada akses Logcat crash
            // asli dari device buat konfirmasi baris persisnya — jadi INI MITIGASI DEFENSIF,
            // BUKAN perbaikan root-cause-confirmed. Bungkus try-catch: kalau parsing-nya
            // throw APAPUN, blockquote itu jatuh jadi Block.Text biasa (prefix "> " ikut
            // kebawa apa adanya per baris — DATA TETAP UTUH, cuma kehilangan styling kotak-
            // nya) daripada bikin seluruh app force-close pas Materi-nya dibuka.
            val quoteMarkdown = quoteLines.joinToString("\n")
            val quoteBlockOrNull = try { quoteBlock(quoteMarkdown) } catch (e: Exception) { null }
            if (quoteBlockOrNull != null) {
                blocks.add(quoteBlockOrNull)
            } else {
                blocks.add(textBlock(quoteLines.joinToString("\n") { l -> if (l.isBlank()) ">" else "> $l" }))
            }
            i = j
        } else if (!inCodeFence && LOCAL_IMAGE_LINE.matches(line.trim())) {
            flushText()
            val (alt, path) = LOCAL_IMAGE_LINE.find(line.trim())!!.destructured
            blocks.add(Block.Image(newId(), alt, path))
            i++
        } else if (line.isBlank()) {
            if (textLines.isNotEmpty()) {
                if (textLines.joinToString("\n").length >= PARAGRAPH_SPLIT_THRESHOLD) {
                    flushText()
                } else {
                    pendingBlankLine = true
                }
            }
            i++
        } else {
            if (pendingBlankLine) { textLines.add(""); pendingBlankLine = false }
            textLines.add(line)
            if (line.trimStart().startsWith("```")) inCodeFence = !inCodeFence
            i++
        }
    }
    flushText()
    return if (blocks.isEmpty()) listOf(textBlock("")) else blocks
}

/** Gabung ulang semua blok jadi satu string markdown — dipakai buat simpan/word-count.
 *  [FIX12] Block.Text sebelumnya pakai nativeState.text MENTAH — sejak migrasi ke
 *  NativeTextState, .text itu SENGAJA polos tanpa "**"/"*"/dst (ada di .inlineStyles
 *  terpisah, lihat MarkdownStyleCodec.kt/NativeTextState.kt), jadi Bold/Italic/Underline/
 *  Strikethrough/Code yang dipasang lewat toolbar KETINGGALAN diam-diam tiap kali materi
 *  disimpan — cuma teks polosnya doang yang nyangkut. Block.Quote di baris bawahnya udah
 *  BENER manggil .toMarkdown() dari awal; Block.Text sekarang disamain. */
internal fun blocksToText(blocks: List<Block>): String =
    blocks.mapNotNull { block ->
        when (block) {
            // Blok teks kosong hanya tempat mengetik; tidak ikut disimpan supaya tidak menumpuk baris kosong.
            is Block.Text -> block.nativeState.toMarkdown().takeIf { it.isNotBlank() }
            is Block.Quote -> block.state.toMarkdown().lines().joinToString("\n") { l -> addQuotePrefix(l) }
            is Block.Table -> buildTableMarkdown(block.rows.map { row -> row.toList() })
            is Block.Image -> "![${block.alt}](${block.path})"
        }
    }.joinToString("\n\n")

private fun stripQuotePrefix(line: String): String = line.trimStart().removePrefix(">").removePrefix(" ")

private fun addQuotePrefix(line: String): String = if (line.isBlank()) ">" else "> $line"
