package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ActivityReportExporter {

    fun exportPdfReport(context: Context, rangeStats: FirestoreManager.RangeUsageStats, daysLabel: String, childEmail: String) {
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.BLACK
                textSize = 20f
                isFakeBoldText = true
            }

            val textPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 12f
            }

            val headerPaint = Paint().apply {
                color = Color.BLUE
                textSize = 14f
                isFakeBoldText = true
            }

            var y = 50f

            // Title Header
            canvas.drawText("PARENTAL CONTROL ACTIVITY REPORT", 40f, y, titlePaint)
            y += 25f
            val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Child Account: $childEmail", 40f, y, textPaint)
            y += 18f
            canvas.drawText("Report Range: $daysLabel | Generated: $dateStr", 40f, y, textPaint)
            y += 30f

            canvas.drawLine(40f, y, 555f, y, titlePaint)
            y += 25f

            // Summary Section
            canvas.drawText("1. USAGE SUMMARY", 40f, y, headerPaint)
            y += 20f

            val totalMins = rangeStats.totalMs / (1000 * 60)
            val totalHrs = totalMins / 60
            val totalRemMins = totalMins % 60

            val avgMins = rangeStats.dailyAverageMs / (1000 * 60)
            val avgHrs = avgMins / 60
            val avgRemMins = avgMins % 60

            canvas.drawText("Total Screen Time: ${totalHrs}h ${totalRemMins}m", 60f, y, textPaint)
            y += 18f
            canvas.drawText("Daily Average: ${avgHrs}h ${avgRemMins}m", 60f, y, textPaint)
            y += 30f

            // Top Apps Section
            canvas.drawText("2. TOP APPS USED IN RANGE", 40f, y, headerPaint)
            y += 20f

            val topApps = rangeStats.appTotals.toList().sortedByDescending { it.second }.take(10)
            if (topApps.isEmpty()) {
                canvas.drawText("No app usage recorded during this period.", 60f, y, textPaint)
                y += 20f
            } else {
                topApps.forEachIndexed { index, (pkg, ms) ->
                    val appMins = ms / (1000 * 60)
                    val appHrs = appMins / 60
                    val remMins = appMins % 60
                    val timeStr = if (appHrs > 0) "${appHrs}h ${remMins}m" else "${remMins}m"
                    canvas.drawText("${index + 1}. $pkg - $timeStr", 60f, y, textPaint)
                    y += 18f
                }
            }

            pdfDocument.finishPage(page)

            // Save File
            val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val reportFile = File(docsDir, "Activity_Report_${System.currentTimeMillis()}.pdf")
            FileOutputStream(reportFile).use { out ->
                pdfDocument.writeTo(out)
            }

            shareFile(context, reportFile, "application/pdf")
        } catch (e: Exception) {
            Log.e("ReportExporter", "Error generating PDF report", e)
        } finally {
            pdfDocument.close()
        }
    }

    fun exportCsvReport(context: Context, rangeStats: FirestoreManager.RangeUsageStats, daysLabel: String) {
        try {
            val csvBuilder = StringBuilder()
            val safeRange = SecurityUtils.sanitizeCsvCell(daysLabel)
            csvBuilder.append("Report Range,$safeRange\n")
            csvBuilder.append("Package Name,Total Time (Minutes)\n")

            rangeStats.appTotals.forEach { (pkg, ms) ->
                val mins = ms / (1000 * 60)
                val safePkg = SecurityUtils.sanitizeCsvCell(pkg)
                csvBuilder.append("$safePkg,$mins\n")
            }

            val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val csvFile = File(docsDir, "Activity_Data_${System.currentTimeMillis()}.csv")
            csvFile.writeText(csvBuilder.toString())

            shareFile(context, csvFile, "text/csv")
        } catch (e: Exception) {
            Log.e("ReportExporter", "Error generating CSV report", e)
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Export Activity Report")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}