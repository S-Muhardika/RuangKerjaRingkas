package com.ruangkerja.companion.report

import com.ruangkerja.companion.data.db.displayName
import com.ruangkerja.companion.data.db.isRootNotes
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.StaticLayout
import android.text.TextPaint
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.data.db.Workspace
import com.ruangkerja.companion.ui.components.parseTableLines
import com.ruangkerja.companion.util.DateUtils
import com.ruangkerja.companion.util.NoteImages
import com.ruangkerja.companion.util.isQuoteLine
import com.ruangkerja.companion.util.isTableRow
import com.ruangkerja.companion.util.isTableSeparator
import com.ruangkerja.companion.util.stripQuotePrefix
import java.io.File

data class ChapterReportData(
    val chapter: Chapter,
    val materials: List<Material>,
    val flashcardCount: Int
)

data class WorkspaceReportData(
    val workspace: Workspace,
    val chapters: List<ChapterReportData>,
    val tasks: List<Task>
)

object ReportPdfBuilder {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 48f
    private const val FOOTER_RESERVE = 14f
    private const val QUOTE_PAD = 8f
    private const val QUOTE_BAR_W = 3f
    private const val TABLE_CELL_PAD = 6f
    private const val IMAGE_MAX_H = 320f
    private const val IMAGE_MAX_PX = 800
    private val TASK_STATUS_LABEL = arrayOf("Belum", "Dikerjakan", "Selesai")

    private fun loadImage(file: File): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > IMAGE_MAX_PX) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.RGB_565 }
        if (bounds.outWidth <= 0) null else BitmapFactory.decodeFile(file.path, options)
    } catch (e: OutOfMemoryError) {
        null
    }

    private fun render(data: WorkspaceReportData, imagesDir: File): PdfDocument {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        fun drawFooter() {
            val p = TextPaint().apply { textSize = 9f; color = Color.GRAY; isAntiAlias = true }
            canvas.drawText("Ruang Kerja Ringkas  •  Halaman $pageNum", MARGIN, PAGE_H - MARGIN / 2f, p)
        }

        fun finishCurrentPage() {
            drawFooter()
            doc.finishPage(page)
        }

        fun newPage() {
            finishCurrentPage()
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = MARGIN
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_H - MARGIN - FOOTER_RESERVE) newPage()
        }

        fun drawParagraph(text: String, size: Float, color: Int, bold: Boolean = false, spaceBefore: Float = 0f, spaceAfter: Float = 8f, indent: Float = 0f) {
            if (text.isBlank()) return
            val paint = TextPaint().apply {
                textSize = size
                this.color = color
                typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                isAntiAlias = true
            }
            val width = (PAGE_W - 2 * MARGIN - indent).toInt()
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setLineSpacing(2f, 1.1f)
                .build()
            ensureSpace(spaceBefore + layout.height + spaceAfter)
            y += spaceBefore
            canvas.save()
            canvas.translate(MARGIN + indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + spaceAfter
        }

        fun drawDivider(spaceAfter: Float = 12f) {
            ensureSpace(1f + spaceAfter)
            val paint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
            canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, paint)
            y += spaceAfter
        }

        fun drawQuoteBox(text: String, spaceAfter: Float = 8f) {
            if (text.isBlank()) return
            val paint = TextPaint().apply { textSize = 11f; color = Color.rgb(70, 70, 70); isAntiAlias = true }
            val innerWidth = (PAGE_W - 2 * MARGIN - 2 * QUOTE_PAD - QUOTE_BAR_W).toInt()
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, innerWidth)
                .setLineSpacing(2f, 1.1f).build()
            val boxHeight = layout.height + 2 * QUOTE_PAD
            ensureSpace(boxHeight + spaceAfter)
            val boxTop = y
            canvas.drawRect(MARGIN, boxTop, PAGE_W - MARGIN, boxTop + boxHeight, Paint().apply { color = Color.rgb(245, 245, 245) })
            canvas.drawRect(MARGIN, boxTop, MARGIN + QUOTE_BAR_W, boxTop + boxHeight, Paint().apply { color = Color.rgb(150, 150, 150) })
            canvas.save()
            canvas.translate(MARGIN + QUOTE_BAR_W + QUOTE_PAD, boxTop + QUOTE_PAD)
            layout.draw(canvas)
            canvas.restore()
            y = boxTop + boxHeight + spaceAfter
        }

        fun drawTable(rows: List<List<String>>, spaceAfter: Float = 10f) {
            if (rows.isEmpty()) return
            val numCols = rows.maxOf { it.size }.coerceAtLeast(1)
            val tableWidth = PAGE_W - 2 * MARGIN
            val colWidth = tableWidth / numCols
            val headerPaint = TextPaint().apply { textSize = 10.5f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
            val bodyPaint = TextPaint().apply { textSize = 10.5f; color = Color.rgb(40, 40, 40); isAntiAlias = true }
            val borderPaint = Paint().apply { color = Color.rgb(200, 200, 200); strokeWidth = 1f }
            rows.forEachIndexed { rIdx, row ->
                val paint = if (rIdx == 0) headerPaint else bodyPaint
                val cellLayouts = (0 until numCols).map { c ->
                    val text = row.getOrElse(c) { "" }
                    StaticLayout.Builder.obtain(text, 0, text.length, paint, (colWidth - 2 * TABLE_CELL_PAD).toInt().coerceAtLeast(20))
                        .setLineSpacing(1f, 1f).build()
                }
                val rowHeight = (cellLayouts.maxOfOrNull { it.height } ?: 0) + 2 * TABLE_CELL_PAD
                ensureSpace(rowHeight)
                val rowTop = y
                if (rIdx == 0) canvas.drawRect(MARGIN, rowTop, MARGIN + tableWidth, rowTop + rowHeight, Paint().apply { color = Color.rgb(235, 235, 235) })
                cellLayouts.forEachIndexed { c, layout ->
                    canvas.save()
                    canvas.translate(MARGIN + c * colWidth + TABLE_CELL_PAD, rowTop + TABLE_CELL_PAD)
                    layout.draw(canvas)
                    canvas.restore()
                }
                for (c in 0..numCols) canvas.drawLine(MARGIN + c * colWidth, rowTop, MARGIN + c * colWidth, rowTop + rowHeight, borderPaint)
                canvas.drawLine(MARGIN, rowTop, MARGIN + tableWidth, rowTop, borderPaint)
                canvas.drawLine(MARGIN, rowTop + rowHeight, MARGIN + tableWidth, rowTop + rowHeight, borderPaint)
                y = rowTop + rowHeight
            }
            y += spaceAfter
        }

        fun drawImage(name: String, indent: Float = 32f, spaceAfter: Float = 8f) {
            val bitmap = loadImage(File(imagesDir, name))
            if (bitmap == null) {
                drawParagraph("(foto tidak ada di perangkat ini)", 10f, Color.GRAY, indent = indent)
                return
            }
            val scale = minOf((PAGE_W - 2 * MARGIN - indent) / bitmap.width, IMAGE_MAX_H / bitmap.height, 1f)
            val width = bitmap.width * scale
            val height = bitmap.height * scale
            ensureSpace(height + spaceAfter)
            canvas.drawBitmap(bitmap, null, RectF(MARGIN + indent, y, MARGIN + indent + width, y + height), Paint(Paint.FILTER_BITMAP_FLAG))
            y += height + spaceAfter
        }

        val ws = data.workspace
        val total = data.tasks.size
        val done = data.tasks.count { it.status == 2 }
        val inProgress = data.tasks.count { it.status == 1 }
        val todo = data.tasks.count { it.status == 0 }
        val pct = if (total > 0) done * 100 / total else 0

        drawParagraph(ws.name, 22f, Color.BLACK, bold = true, spaceAfter = 4f)
        drawParagraph("Laporan Ruang Kerja  •  ${DateUtils.formatDisplayDateLong(System.currentTimeMillis())}", 11f, Color.DKGRAY, spaceAfter = if (ws.description.isNotBlank()) 10f else 14f)
        if (ws.description.isNotBlank()) drawParagraph(ws.description, 12f, Color.rgb(70, 70, 70), spaceAfter = 14f)
        drawDivider()

        drawParagraph("Ringkasan Progres", 15f, Color.BLACK, bold = true, spaceAfter = 6f)
        val progressLine = if (total > 0) "${data.chapters.count { !it.chapter.isRootNotes }} bagian   •   $done dari $total todo selesai ($pct%)" else "${data.chapters.count { !it.chapter.isRootNotes }} bagian   •   Belum ada todo"
        drawParagraph(progressLine, 12f, Color.rgb(40, 40, 40), spaceAfter = 3f)
        drawParagraph("Dikerjakan: $inProgress     Belum dikerjakan: $todo", 11f, Color.GRAY, spaceAfter = 14f)
        drawDivider()

        drawParagraph("Rincian Bagian", 15f, Color.BLACK, bold = true, spaceAfter = 8f)
        if (data.chapters.isEmpty()) {
            drawParagraph("Belum ada bagian di ruang kerja ini.", 11f, Color.GRAY, spaceAfter = 8f)
        } else {
            data.chapters.forEachIndexed { i, cd ->
                val ch = cd.chapter
                drawParagraph("${i + 1}. ${ch.displayName}", 13f, Color.BLACK, bold = true, spaceBefore = if (i > 0) 14f else 0f, spaceAfter = 3f)
                if (ch.description.isNotBlank()) drawParagraph(ch.description, 11f, Color.rgb(90, 90, 90), spaceAfter = 3f, indent = 16f)
                val metaParts = buildList {
                    add("${cd.materials.size} catatan")
                    if (cd.flashcardCount > 0) add("${cd.flashcardCount} flashcard")
                }
                drawParagraph(metaParts.joinToString("   •   "), 10.5f, Color.GRAY, spaceAfter = 6f, indent = 16f)

                if (cd.materials.isEmpty()) {
                    drawParagraph("Belum ada catatan di bagian ini.", 10.5f, Color.GRAY, spaceAfter = 4f, indent = 16f)
                }
                cd.materials.forEachIndexed { j, mat ->
                    val matNum = "${i + 1}.${j + 1}"
                    drawParagraph("$matNum  ${mat.title.ifBlank { "Catatan ${j + 1}" }}", 12f, Color.rgb(25, 25, 25), bold = true, spaceBefore = 8f, spaceAfter = 4f, indent = 16f)
                    if (mat.content.isBlank()) {
                        drawParagraph("(kosong)", 10.5f, Color.GRAY, spaceAfter = 4f, indent = 32f)
                    } else {
                        var subNum = 0
                        var orderedNum = 0
                        parseMdLines(mat.content).forEach { line ->
                            if (line !is MdLine.Bullet || !line.ordered) orderedNum = 0
                            when (line) {
                                is MdLine.Heading -> when {
                                    line.level <= 1 -> {
                                        subNum++
                                        drawParagraph("$matNum.$subNum  ${line.text}", 12f, Color.rgb(25, 25, 25), bold = true, spaceBefore = 8f, spaceAfter = 3f, indent = 32f)
                                    }
                                    line.level == 2 -> drawParagraph(line.text, 11f, Color.rgb(55, 55, 55), bold = true, spaceBefore = 5f, spaceAfter = 2f, indent = 32f)
                                    else -> drawParagraph(line.text, 10.5f, Color.rgb(90, 90, 90), bold = false, spaceBefore = 4f, spaceAfter = 2f, indent = 32f)
                                }
                                is MdLine.Para -> drawParagraph(line.text, 11f, Color.rgb(60, 60, 60), spaceAfter = 4f, indent = 32f)
                                is MdLine.Bullet -> if (line.ordered) {
                                    orderedNum++
                                    drawParagraph("$orderedNum.  ${line.text}", 11f, Color.rgb(60, 60, 60), spaceAfter = 2f, indent = 44f)
                                } else {
                                    drawParagraph("•  ${line.text}", 11f, Color.rgb(60, 60, 60), spaceAfter = 2f, indent = 44f)
                                }
                                is MdLine.Table -> drawTable(line.rows)
                                is MdLine.Quote -> drawQuoteBox(line.text)
                                is MdLine.Image -> drawImage(line.name)
                            }
                        }
                    }
                }
            }
        }

        if (data.tasks.isNotEmpty()) {
            drawDivider()
            drawParagraph("Todo List", 15f, Color.BLACK, bold = true, spaceAfter = 8f)
            data.tasks.sortedBy { it.status }.forEachIndexed { i, t ->
                val statusLabel = TASK_STATUS_LABEL.getOrElse(t.status) { "?" }
                val deadlinePart = if (t.deadline.isNotBlank()) "  •  Tenggat: ${t.deadline} ${t.deadlineTime}".trimEnd() else ""
                drawParagraph("•  ${t.title}  —  $statusLabel$deadlinePart", 11.5f, Color.rgb(40, 40, 40), spaceBefore = if (i > 0) 3f else 0f, spaceAfter = 2f, indent = 16f)
            }
        }

        finishCurrentPage()
        return doc
    }

    private fun safeFileName(workspaceName: String): String =
        "Laporan ${workspaceName.replace(Regex("[^A-Za-z0-9 _-]"), "").take(40).ifBlank { "Laporan" }}.pdf"

    fun build(context: Context, data: WorkspaceReportData): File {
        val doc = render(data, File(context.filesDir, NoteImages.DIR))
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, safeFileName(data.workspace.name))
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun buildToDocuments(context: Context, data: WorkspaceReportData): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val doc = render(data, File(context.filesDir, NoteImages.DIR))
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, safeFileName(data.workspace.name))
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOCUMENTS}/Ruang Kerja")
        }
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values) ?: return null
        resolver.openOutputStream(uri)?.use { out -> doc.writeTo(out) }
        doc.close()
        return uri
    }

    private sealed class MdLine {
        data class Heading(val level: Int, val text: String) : MdLine()
        data class Para(val text: String) : MdLine()
        data class Bullet(val text: String, val ordered: Boolean) : MdLine()
        data class Table(val rows: List<List<String>>) : MdLine()
        data class Quote(val text: String) : MdLine()
        data class Image(val name: String) : MdLine()
    }

    private val bulletRegexMd = Regex("^\\s*(?:[-*•▪◦]|\\d+[.)])\\s+")
    private val MD_HEADING_LINE = Regex("^(#{1,6})\\s+(.*)")
    private val MD_BOLD = Regex("\\*\\*(.+?)\\*\\*")
    private val MD_ITALIC_STAR = Regex("(?<!\\w)\\*(.+?)\\*(?!\\w)")
    private val MD_ITALIC_UNDERSCORE = Regex("(?<!\\w)_(.+?)_(?!\\w)")
    private val MD_CODE = Regex("`(.+?)`")
    private val SPACE_RUN = Regex("\\s{2,}")
    private val orderedMarkerRegexMd = Regex("^\\s*\\d+[.)]\\s+")
    private val stripLeadingLabelMd = Regex("^(?:\\d+|[A-Za-z])[.)]\\s+")

    private fun parseMdLines(raw: String): List<MdLine> {
        val lines = raw.lines()
        val result = mutableListOf<MdLine>()
        val buf = StringBuilder()
        var bufIsBullet = false
        var bufIsOrdered = false
        fun flushBuf() {
            val t = buf.toString().trim()
            if (t.isNotEmpty()) {
                result.add(if (bufIsBullet) MdLine.Bullet(cleanInline(t), bufIsOrdered) else MdLine.Para(cleanInline(t)))
            }
            buf.clear()
            bufIsBullet = false
            bufIsOrdered = false
        }
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            val headingMatch = MD_HEADING_LINE.find(line)
            val isBulletLine = bulletRegexMd.containsMatchIn(line)
            val imageName = NoteImages.nameIfImageLine(line)
            when {
                imageName != null -> {
                    flushBuf()
                    result.add(MdLine.Image(imageName))
                    i++
                }
                isTableRow(line) && i + 1 < lines.size && isTableSeparator(lines[i + 1]) -> {
                    flushBuf()
                    val tableLines = mutableListOf(line, lines[i + 1].trim())
                    var j = i + 2
                    while (j < lines.size && isTableRow(lines[j])) { tableLines.add(lines[j].trim()); j++ }
                    result.add(MdLine.Table(parseTableLines(tableLines)))
                    i = j
                }
                isQuoteLine(line) -> {
                    flushBuf()
                    val quoteLines = mutableListOf(stripQuotePrefix(line))
                    var j = i + 1
                    while (j < lines.size && isQuoteLine(lines[j])) { quoteLines.add(stripQuotePrefix(lines[j])); j++ }
                    result.add(MdLine.Quote(cleanInline(quoteLines.joinToString(" "))))
                    i = j
                }
                headingMatch != null -> {
                    flushBuf()
                    result.add(MdLine.Heading(headingMatch.groupValues[1].length, stripLeadingLabelMd.replace(cleanInline(headingMatch.groupValues[2].trim()), "")))
                    i++
                }
                line.isEmpty() -> { flushBuf(); i++ }
                isBulletLine -> {
                    flushBuf()
                    bufIsOrdered = orderedMarkerRegexMd.containsMatchIn(line)
                    buf.append(bulletRegexMd.replace(line, ""))
                    bufIsBullet = true
                    i++
                }
                else -> {
                    if (buf.isNotEmpty()) buf.append(" ")
                    buf.append(line)
                    i++
                }
            }
        }
        flushBuf()
        return result
    }

    private fun cleanInline(text: String): String = NoteImages.hidePaths(text)
        .replace(MD_BOLD, "$1")
        .replace(MD_ITALIC_STAR, "$1")
        .replace(MD_ITALIC_UNDERSCORE, "$1")
        .replace(MD_CODE, "$1")
        .replace(SPACE_RUN, " ")
        .trim()
}
