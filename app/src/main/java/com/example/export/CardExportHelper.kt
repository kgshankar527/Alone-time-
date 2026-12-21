package com.example.export

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.AttendanceCalculations
import com.example.data.AttendanceRecord
import com.example.data.CompanyProfile
import com.example.data.DayAttendance
import com.example.data.Worker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CardExportHelper {

    fun shareAttendanceCardToWhatsApp(
        context: Context,
        profile: CompanyProfile,
        worker: Worker,
        monthKey: String,
        record: AttendanceRecord?
    ) {
        val bitmap = renderAttendanceCardBitmap(profile, worker, monthKey, record)
        val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val safeName = "${profile.companyName.ifBlank { "Attendance" }}_${worker.name.ifBlank { "Worker" }}_$monthKey"
            .replace(Regex("[^\\w.-]+"), "_")
        val imageFile = File(sharedDir, "${safeName}_attendance.png")
        FileOutputStream(imageFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        val clip = ClipData.newRawUri("Attendance Card", uri)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            // Prefer WhatsApp if installed; fall back to standard share chooser
            setPackage("com.whatsapp")
        }
        val chooser = if (shareIntent.resolveActivity(context.packageManager) != null) {
            shareIntent
        } else {
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = clip
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                "Attendance Card Photo Share करें"
            )
        }
        context.startActivity(chooser)
    }

    suspend fun shareAppApk(context: Context): Result<Unit> {
        return try {
            val apkFile = withContext(Dispatchers.IO) {
                val sourceApk = File(context.applicationInfo.sourceDir)
                val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
                val destApk = File(sharedDir, "Attendance_Card.apk")
                val needsCopy = !destApk.exists() ||
                    destApk.length() != sourceApk.length() ||
                    sourceApk.lastModified() > destApk.lastModified()
                if (needsCopy) {
                    sourceApk.inputStream().use { input ->
                        destApk.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                destApk
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri("Attendance_Card.apk", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "APK Share करें")
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun printAttendanceCardPdf(
        context: Context,
        profile: CompanyProfile,
        worker: Worker,
        monthKey: String,
        record: AttendanceRecord?
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Attendance_${worker.name.ifBlank { "Worker" }}_$monthKey"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    val pdf = PdfDocument()
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = pdf.startPage(pageInfo)
                    drawCardOnCanvas(page.canvas, 595, 842, profile, worker, monthKey, record)
                    pdf.finishPage(page)
                    try {
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            pdf.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    } finally {
                        pdf.close()
                    }
                }
            },
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .build()
        )
    }

    fun printMonthlyReportPdf(
        context: Context,
        profile: CompanyProfile,
        workers: List<Worker>,
        records: List<AttendanceRecord>,
        monthKey: String
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Monthly_Salary_Sheet_$monthKey"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    val pdf = PdfDocument()
                    val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
                    val page = pdf.startPage(pageInfo)
                    drawReportOnCanvas(page.canvas, 842, 595, profile, workers, records, monthKey)
                    pdf.finishPage(page)
                    try {
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            pdf.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    } finally {
                        pdf.close()
                    }
                }
            },
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                .build()
        )
    }

    private fun renderAttendanceCardBitmap(
        profile: CompanyProfile,
        worker: Worker,
        monthKey: String,
        record: AttendanceRecord?
    ): Bitmap {
        val width = 900
        val height = 1220
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawCardOnCanvas(canvas, width, height, profile, worker, monthKey, record)
        return bitmap
    }

    private fun drawCardOnCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        profile: CompanyProfile,
        worker: Worker,
        monthKey: String,
        record: AttendanceRecord?
    ) {
        val scale = width / 900f
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val borderPaint = Paint().apply {
            color = Color.parseColor("#2C3E50")
            style = Paint.Style.STROKE
            strokeWidth = 3f * scale
        }
        val pad = 22f * scale
        canvas.drawRect(pad, pad, width - pad, height - pad, borderPaint)

        // Subtle watermark
        canvas.save()
        canvas.translate(width / 2f, height * 0.52f)
        canvas.rotate(-18f)
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(20, 176, 48, 96)
            style = Paint.Style.STROKE
            strokeWidth = 10f * scale
        }
        canvas.drawCircle(0f, 0f, 150f * scale, wmPaint)
        val wmText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(20, 176, 48, 96)
            textSize = 90f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(AttendanceCalculations.getLogoInitials(profile.companyName), 0f, 30f * scale, wmText)
        canvas.restore()

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B03060")
            textSize = 30f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#555555")
            textSize = 16f * scale
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.companyName.ifBlank { "ATTENDANCE CARD" }, width / 2f, 64f * scale, titlePaint)
        if (profile.companyAddr.isNotBlank()) {
            canvas.drawText(profile.companyAddr, width / 2f, 88f * scale, subtitlePaint)
        }

        val infoLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 17f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            "Name: ${worker.name.ifBlank { "-" }}     ID: ${worker.card.ifBlank { "-" }}",
            40f * scale,
            122f * scale,
            infoLinePaint
        )
        canvas.drawText(
            "Address: ${worker.address.ifBlank { "-" }}     Month: ${AttendanceCalculations.formatMonthLabel(monthKey, full = true)}",
            40f * scale,
            148f * scale,
            infoLinePaint
        )

        val tableLeft = 36f * scale
        val tableRight = width - 36f * scale
        val tableWidth = tableRight - tableLeft
        val colFractions = floatArrayOf(0f, 0.12f, 0.32f, 0.52f, 0.76f, 1.0f)
        val headers = arrayOf("Date", "P / A", "All Time", "उपादेयता (₹)", "Sign")

        val tableTop = 168f * scale
        val headerH = 34f * scale
        val daysCount = AttendanceCalculations.daysInMonth(monthKey)
        val rowH = ((height - 320f * scale - headerH) / daysCount).coerceAtMost(28f * scale)

        val headerBg = Paint().apply { color = Color.parseColor("#2C3E50") }
        canvas.drawRect(tableLeft, tableTop, tableRight, tableTop + headerH, headerBg)
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        for (c in 0 until 5) {
            val xCenter = tableLeft + tableWidth * (colFractions[c] + colFractions[c + 1]) / 2f
            canvas.drawText(headers[c], xCenter, tableTop + 22f * scale, headerText)
        }

        val gridPaint = Paint().apply {
            color = Color.parseColor("#888888")
            style = Paint.Style.STROKE
            strokeWidth = 1f * scale
        }
        val altBg = Paint().apply { color = Color.parseColor("#F5F7FA") }
        val cellText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 14f * scale
            textAlign = Paint.Align.CENTER
        }

        for (d in 1..daysCount) {
            val yTop = tableTop + headerH + (d - 1) * rowH
            val yBot = yTop + rowH
            if (d % 2 == 0) canvas.drawRect(tableLeft, yTop, tableRight, yBot, altBg)
            canvas.drawRect(tableLeft, yTop, tableRight, yBot, gridPaint)
            for (c in 1 until 5) {
                val x = tableLeft + tableWidth * colFractions[c]
                canvas.drawLine(x, yTop, x, yBot, gridPaint)
            }
            val entry = DayAttendance.fromMap(record?.days?.get(d.toString()))
            val values = arrayOf(
                d.toString().padStart(2, '0'),
                entry.status,
                entry.allTime,
                entry.upad,
                entry.sign
            )
            val textY = yTop + rowH * 0.68f
            for (c in 0 until 5) {
                cellText.color = when {
                    c == 1 && values[c] == "P" -> Color.parseColor("#177A2E")
                    c == 1 && values[c] == "A" -> Color.parseColor("#C00000")
                    c == 1 && values[c] == "½" -> Color.parseColor("#8A6D00")
                    else -> Color.parseColor("#111827")
                }
                cellText.typeface = if (c == 0 || c == 1) {
                    Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                } else {
                    Typeface.DEFAULT
                }
                val xCenter = tableLeft + tableWidth * (colFractions[c] + colFractions[c + 1]) / 2f
                canvas.drawText(values[c].take(14), xCenter, textY, cellText)
            }
        }

        val summary = AttendanceCalculations.calculateSummary(record)
        val sumTop = tableTop + headerH + daysCount * rowH + 18f * scale
        val sumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2937")
            textSize = 16f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            "Present (P): ${summary.present}    Half (½): ${summary.half}    Absent (A): ${summary.absent}    All Time: ${AttendanceCalculations.formatNumber(summary.totalHours)}",
            40f * scale,
            sumTop + 18f * scale,
            sumPaint
        )
        sumPaint.color = Color.parseColor("#B03060")
        canvas.drawText(
            "Eff. Days: ${AttendanceCalculations.formatNumber(summary.effectiveDays)}    Gross: ${AttendanceCalculations.formatInr(summary.grossPay)}    उपादेयता: ${AttendanceCalculations.formatInr(summary.totalUpad)}    Net Salary: ${AttendanceCalculations.formatInr(summary.netSalary)}",
            40f * scale,
            sumTop + 44f * scale,
            sumPaint
        )

        val signY = height - 48f * scale
        val signLine = Paint().apply {
            color = Color.parseColor("#333333")
            strokeWidth = 1.5f * scale
        }
        canvas.drawLine(60f * scale, signY - 18f * scale, 340f * scale, signY - 18f * scale, signLine)
        canvas.drawLine(width - 340f * scale, signY - 18f * scale, width - 60f * scale, signY - 18f * scale, signLine)
        val signLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#333333")
            textSize = 14f * scale
            textAlign = Paint.Align.CENTER
        }
        val signVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A3A5A")
            textSize = 16f * scale
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(record?.workerSign.orEmpty(), 200f * scale, signY - 24f * scale, signVal)
        canvas.drawText(profile.workerSignLabel.ifBlank { "Worker Signature" }, 200f * scale, signY, signLabel)
        canvas.drawText(profile.authSign, width - 200f * scale, signY - 24f * scale, signVal)
        canvas.drawText(profile.authSignLabel.ifBlank { "Authorized Signature" }, width - 200f * scale, signY, signLabel)
    }

    private fun drawReportOnCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        profile: CompanyProfile,
        workers: List<Worker>,
        records: List<AttendanceRecord>,
        monthKey: String
    ) {
        val bg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B03060")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2C3E50")
            textSize = 13f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.companyName.ifBlank { "MONTHLY SALARY SHEET" }, width / 2f, 40f, title)
        canvas.drawText(
            "सभी वर्कर्स की मासिक सैलरी शीट — ${AttendanceCalculations.formatMonthLabel(monthKey, full = true)}",
            width / 2f,
            60f,
            sub
        )

        val left = 24f
        val right = width - 24f
        val totalW = right - left
        val weights = floatArrayOf(0.04f, 0.21f, 0.08f, 0.07f, 0.05f, 0.05f, 0.05f, 0.06f, 0.06f, 0.09f, 0.08f, 0.09f, 0.07f)
        val headers = arrayOf("#", "Worker Name", "ID", "Rate", "P", "½", "A", "Eff.", "OT", "Gross", "उपादेयता", "Net", "Sign")

        var y = 82f
        val rowH = 22f
        val hBg = Paint().apply { color = Color.parseColor("#2C3E50") }
        canvas.drawRect(left, y, right, y + rowH, hBg)

        val hText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val grid = Paint().apply {
            color = Color.parseColor("#777777")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        var xCursor = left
        for (i in headers.indices) {
            val w = totalW * weights[i]
            canvas.drawText(headers[i], xCursor + w / 2f, y + 14.5f, hText)
            xCursor += w
        }
        y += rowH

        val cell = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }
        val recordMap = records.associateBy { it.id }

        var sumP = 0
        var sumH = 0
        var sumA = 0
        var sumEff = 0.0
        var sumOt = 0.0
        var sumGross = 0L
        var sumUpad = 0L
        var sumNet = 0L

        workers.take(20).forEachIndexed { idx, w ->
            val rec = recordMap[AttendanceCalculations.recordId(w.id, monthKey)]
            val s = AttendanceCalculations.calculateSummary(rec)
            sumP += s.present; sumH += s.half; sumA += s.absent
            sumEff += s.effectiveDays; sumOt += s.totalHours
            sumGross += s.grossPay; sumUpad += s.totalUpad; sumNet += s.netSalary

            val values = arrayOf(
                "${idx + 1}",
                w.name.ifBlank { "Worker ${idx + 1}" }.take(22),
                w.card.ifBlank { "-" }.take(8),
                "₹${AttendanceCalculations.formatNumber(rec?.rate ?: 0.0)}",
                "${s.present}",
                "${s.half}",
                "${s.absent}",
                AttendanceCalculations.formatNumber(s.effectiveDays),
                AttendanceCalculations.formatNumber(s.totalHours),
                AttendanceCalculations.formatInr(s.grossPay),
                AttendanceCalculations.formatInr(s.totalUpad),
                AttendanceCalculations.formatInr(s.netSalary),
                rec?.workerSign.orEmpty().take(8)
            )
            xCursor = left
            for (i in values.indices) {
                val cw = totalW * weights[i]
                canvas.drawRect(Rect(xCursor.toInt(), y.toInt(), (xCursor + cw).toInt(), (y + rowH).toInt()), grid)
                cell.textAlign = if (i == 1) Paint.Align.LEFT else Paint.Align.CENTER
                val tx = if (i == 1) xCursor + 4f else xCursor + cw / 2f
                canvas.drawText(values[i], tx, y + 14.5f, cell)
                xCursor += cw
            }
            y += rowH
        }

        // Grand total row
        val footBg = Paint().apply { color = Color.parseColor("#FFF8FA") }
        canvas.drawRect(left, y, right, y + rowH + 2f, footBg)
        canvas.drawRect(left, y, right, y + rowH + 2f, grid)
        val totals = arrayOf(
            "", "कुल योग (Grand Total):", "", "",
            "$sumP", "$sumH", "$sumA",
            AttendanceCalculations.formatNumber(sumEff),
            AttendanceCalculations.formatNumber(sumOt),
            AttendanceCalculations.formatInr(sumGross),
            AttendanceCalculations.formatInr(sumUpad),
            AttendanceCalculations.formatInr(sumNet),
            "-"
        )
        cell.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        xCursor = left
        for (i in totals.indices) {
            val cw = totalW * weights[i]
            cell.textAlign = if (i == 1) Paint.Align.LEFT else Paint.Align.CENTER
            val tx = if (i == 1) xCursor + 4f else xCursor + cw / 2f
            canvas.drawText(totals[i], tx, y + 15f, cell)
            xCursor += cw
        }
    }
}
