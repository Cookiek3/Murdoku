package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import com.example.model.PuzzleDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileOutputStream

object MurdokuPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    // Zachte printvriendelijke grijstinten/pasteltinten voor kamers
    private val printRoomTints = intArrayOf(
        Color.rgb(245, 243, 238),
        Color.rgb(235, 240, 245),
        Color.rgb(238, 244, 236),
        Color.rgb(246, 236, 238),
        Color.rgb(242, 237, 246),
        Color.rgb(247, 242, 228),
        Color.rgb(233, 244, 241),
        Color.rgb(239, 239, 236)
    )

    suspend fun writePdfToUri(
        context: Context,
        uri: Uri,
        puzzles: List<PuzzleDefinition>,
        includeSolution: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            try {
                puzzles.forEachIndexed { index, puzzle ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create()
                    val page = document.startPage(pageInfo)
                    drawPuzzlePage(page.canvas, puzzle, includeSolution)
                    document.finishPage(page)
                }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    document.writeTo(out)
                } ?: error("Kon het PDF-bestand niet openen om te schrijven.")
            } finally {
                document.close()
            }
        }
    }

    fun printPuzzles(
        context: Context,
        puzzles: List<PuzzleDefinition>,
        includeSolution: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = if (puzzles.size == 1) {
            "Murdoku NL - Zaak #${puzzles.first().puzzleNumber}"
        } else {
            "Murdoku NL - Puzzelbundel (${puzzles.size} zaken)"
        }

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PrintedPdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                pdfDocument = PrintedPdfDocument(context, newAttributes)
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(puzzles.size)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = pdfDocument ?: return
                try {
                    puzzles.forEachIndexed { idx, puzzle ->
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                            return
                        }
                        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, idx + 1).create()
                        val page = doc.startPage(pageInfo)
                        drawPuzzlePage(page.canvas, puzzle, includeSolution)
                        doc.finishPage(page)
                    }
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                    pdfDocument = null
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
    }

    private fun drawPuzzlePage(canvas: Canvas, puzzle: PuzzleDefinition, includeSolution: Boolean) {
        canvas.drawColor(Color.WHITE)

        val marginX = 40f
        val contentWidth = PAGE_WIDTH - marginX * 2
        var y = 38f

        val inkColor = Color.rgb(28, 27, 24)
        val mutedColor = Color.rgb(92, 88, 79)
        val crimsonColor = Color.rgb(158, 42, 43)

        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimsonColor
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 19f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            strokeWidth = 1.2f
        }

        // Koptekst
        canvas.drawText(
            "MURDOKU NL • ZAAK #${puzzle.puzzleNumber} • ${puzzle.difficulty.labelNl.uppercase()} (${puzzle.difficulty.gridLabel})",
            marginX,
            y,
            eyebrowPaint
        )
        y += 20f
        canvas.drawText(puzzle.titleNl, marginX, y, titlePaint)
        y += 8f
        canvas.drawLine(marginX, y, marginX + contentWidth, y, rulePaint)
        y += 14f

        // Scenario & Korte Spelregels
        y = drawWrappedText(canvas, puzzle.scenarioNl, marginX, y, contentWidth, subtitlePaint, 13f)
        y += 4f
        val rulesNote = "Spelregels: Elke rij, kolom en kamer bevat precies 1 persoon. Op meubels kan niemand staan. De moordenaar is de enige verdachte die diagonaal naast het slachtoffer (${puzzle.persons[0].name}) staat."
        y = drawWrappedText(canvas, rulesNote, marginX, y, contentWidth, subtitlePaint, 12.5f)
        y += 14f

        // Raster links + Verdachtenlijst rechts (of netjes naast elkaar)
        val gridTop = y
        val gridAreaSize = 276f
        val coordMargin = 18f
        val cellSize = (gridAreaSize - coordMargin) / puzzle.gridSize
        val gridLeft = marginX + coordMargin
        val gridBoardTop = gridTop + coordMargin
        val boardPx = cellSize * puzzle.gridSize

        drawPrintGrid(canvas, puzzle, gridLeft, gridBoardTop, cellSize, inkColor, mutedColor)

        // Verdachtenlijst rechts van het raster
        val rightX = gridLeft + boardPx + 22f
        val rightWidth = (marginX + contentWidth) - rightX
        var sy = gridTop + 10f
        canvas.drawText("VERDACHTEN & SLACHTOFFER", rightX, sy, sectionPaint)
        sy += 16f

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        puzzle.persons.forEach { person ->
            canvas.drawRect(rightX, sy - 10f, rightX + 14f, sy + 4f, boxPaint)
            canvas.drawText(person.initial, rightX + 7f, sy + 0.5f, badgeTextPaint)
            val label = if (person.isVictim) "${person.name} (Slachtoffer)" else "${person.name} (${person.role})"
            sy = drawWrappedText(canvas, label, rightX + 20f, sy, rightWidth - 20f, bodyPaint, 12f)
            sy += 6f
        }

        sy += 8f
        canvas.drawText("DADER:", rightX, sy, sectionPaint)
        sy += 14f
        canvas.drawLine(rightX, sy, rightX + rightWidth, sy, rulePaint)
        sy += 14f
        canvas.drawText("TIJD / DATUM:", rightX, sy, subtitlePaint)
        sy += 13f
        canvas.drawLine(rightX, sy, rightX + rightWidth, sy, Paint(rulePaint).apply { strokeWidth = 0.6f })

        // Aanwijzingen onder het hoogste van raster / verdachtenlijst
        y = maxOf(gridBoardTop + boardPx + 24f, sy + 18f)
        canvas.drawText("AANWIJZINGEN", marginX, y, sectionPaint)
        y += 6f
        canvas.drawLine(marginX, y, marginX + contentWidth, y, Paint(rulePaint).apply { strokeWidth = 0.7f })
        y += 16f

        val cluePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        for (clue in puzzle.clues) {
            if (y > PAGE_HEIGHT - (if (includeSolution) 95f else 45f)) break
            // Klein afvinkvakje
            canvas.drawRect(marginX, y - 8.5f, marginX + 9f, y + 0.5f, boxPaint)
            val lineText = "${clue.id}. ${clue.textNl}"
            y = drawWrappedText(canvas, lineText, marginX + 15f, y, contentWidth - 15f, cluePaint, 13.5f)
            y += 5f
        }

        // Optioneel: Oplossing ondersteboven onderaan de pagina
        if (includeSolution) {
            val foldY = PAGE_HEIGHT - 74f
            val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedColor
                strokeWidth = 0.7f
                pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
            }
            canvas.drawLine(marginX, foldY, marginX + contentWidth, foldY, dashPaint)

            val killer = puzzle.persons[puzzle.killerPersonIndex]
            val solSummary = buildString {
                append("OPLOSSING ZAAK #${puzzle.puzzleNumber} — MOORDENAAR: ${killer.name.uppercase()} | ")
                puzzle.persons.forEachIndexed { idx, p ->
                    if (idx > 0) append(" • ")
                    append("${p.name}: ${puzzle.solutionByPerson[idx].toCoordLabel()}")
                }
            }

            val solPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedColor
                textSize = 8.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.save()
            canvas.rotate(180f, PAGE_WIDTH / 2f, PAGE_HEIGHT - 42f)
            drawWrappedText(canvas, solSummary, marginX, PAGE_HEIGHT - 54f, contentWidth, solPaint, 11f)
            canvas.restore()
        }
    }

    private fun drawPrintGrid(
        canvas: Canvas,
        puzzle: PuzzleDefinition,
        left: Float,
        top: Float,
        cellSize: Float,
        inkColor: Int,
        mutedColor: Int
    ) {
        val n = puzzle.gridSize
        val fillPaint = Paint()
        val thinBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(185, 180, 170)
            strokeWidth = 0.7f
        }
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            strokeWidth = 2.4f
            strokeCap = Paint.Cap.SQUARE
        }
        val coordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val roomLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 76, 68)
            textSize = if (n <= 6) 7.5f else 6.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val furnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = if (n <= 6) 8f else 7f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val furnBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(218, 212, 200)
            style = Paint.Style.FILL
        }

        // Coördinaten boven (A..H) en links (1..N)
        for (i in 0 until n) {
            val colChar = ('A' + i).toString()
            canvas.drawText(colChar, left + i * cellSize + cellSize / 2f, top - 6f, coordPaint)
            canvas.drawText((i + 1).toString(), left - 10f, top + i * cellSize + cellSize / 2f + 3f, coordPaint)
        }

        // Kamercel-achtergrond
        val labeledRooms = HashSet<Int>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val roomId = puzzle.roomGrid[r][c]
                val x = left + c * cellSize
                val y = top + r * cellSize
                fillPaint.color = printRoomTints[roomId % printRoomTints.size]
                canvas.drawRect(x, y, x + cellSize, y + cellSize, fillPaint)

                // Meubel weergeven
                val furn = puzzle.furnitureAt(r, c)
                if (furn != null) {
                    val pad = cellSize * 0.14f
                    canvas.drawRoundRect(
                        x + pad,
                        y + pad + 4f,
                        x + cellSize - pad,
                        y + cellSize - pad,
                        4f,
                        4f,
                        furnBoxPaint
                    )
                    canvas.drawText(
                        furn.type.shortLabelNl,
                        x + cellSize / 2f,
                        y + cellSize / 2f + 5f,
                        furnPaint
                    )
                }

                // Kamernaam in het eerste (bovenst-meest-linkse) vakje van elke kamer
                if (roomId !in labeledRooms) {
                    labeledRooms.add(roomId)
                    val roomName = puzzle.rooms[roomId].name
                    val truncated = if (roomName.length > 10 && n >= 7) roomName.take(9) + "." else roomName
                    canvas.drawText(truncated, x + 3f, y + 9f, roomLabelPaint)
                }
            }
        }

        // Dunne rasterlijnen
        for (i in 1 until n) {
            val x = left + i * cellSize
            canvas.drawLine(x, top, x, top + n * cellSize, thinBorderPaint)
            val y = top + i * cellSize
            canvas.drawLine(left, y, left + n * cellSize, y, thinBorderPaint)
        }

        // Dikke kamermuren + buitenrand
        for (r in 0 until n) {
            for (c in 0 until n) {
                val x = left + c * cellSize
                val y = top + r * cellSize
                val rm = puzzle.roomGrid[r][c]
                if (r == 0 || puzzle.roomGrid[r - 1][c] != rm) {
                    canvas.drawLine(x, y, x + cellSize, y, wallPaint)
                }
                if (r == n - 1 || puzzle.roomGrid[r + 1][c] != rm) {
                    canvas.drawLine(x, y + cellSize, x + cellSize, y + cellSize, wallPaint)
                }
                if (c == 0 || puzzle.roomGrid[r][c - 1] != rm) {
                    canvas.drawLine(x, y, x, y + cellSize, wallPaint)
                }
                if (c == n - 1 || puzzle.roomGrid[r][c + 1] != rm) {
                    canvas.drawLine(x + cellSize, y, x + cellSize, y + cellSize, wallPaint)
                }
            }
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        val words = text.split(" ")
        var line = StringBuilder()
        var y = startY
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) <= maxWidth) {
                line = StringBuilder(test)
            } else {
                if (line.isNotEmpty()) {
                    canvas.drawText(line.toString(), x, y, paint)
                    y += lineHeight
                }
                line = StringBuilder(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }
}
