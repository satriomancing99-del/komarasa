package id.komarasa.pos.features.transactions

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.util.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SalesPdfReportGenerator {
    suspend fun exportSalesHistoryToPdf(
        context: Context,
        transactions: List<TransactionEntity>,
        settings: StoreSettings
    ): Boolean = withContext(Dispatchers.IO) {
        val file = generatePdfFromTransactions(context, transactions, settings)
        if (file != null && file.exists()) {
            sharePdfFile(context, file)
            true
        } else false
    }

    private fun generatePdfFromTransactions(
        context: Context,
        transactions: List<TransactionEntity>,
        settings: StoreSettings
    ): File? {
        val pdfDocument = PdfDocument()
        try {
            val itemsPerPage = 8
            val chunks = transactions.chunked(itemsPerPage)
            val totalRevenue = transactions.sumOf { it.total }
            val totalDiscount = transactions.sumOf { it.discount }
            val totalSales = transactions.size
            
            val transactionFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val dateRangeStr = "Periode: ${dateFormat.format(Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000))} s/d ${dateFormat.format(Date())}"
            val subTitlePaint = Paint().apply { color = AndroidColor.DKGRAY; textSize = 10f }
            val textPaint = Paint().apply { color = AndroidColor.BLACK; textSize = 10f }
            val boldTextPaint = Paint().apply { color = AndroidColor.BLACK; textSize = 10f; isFakeBoldText = true }
            val linePaint = Paint().apply { color = AndroidColor.LTGRAY; strokeWidth = 1f }
            
            for ((pageIndex, pageItems) in chunks.withIndex()) {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                var y = 40f
                
                if (pageIndex == 0) {
                    canvas.drawRect(0f, 0f, 595f, 100f, Paint().apply { color = AndroidColor.parseColor("#2C3E50"); style = Paint.Style.FILL })
                    val headerTextPaint = Paint().apply { color = AndroidColor.WHITE; textSize = 22f; isFakeBoldText = true; letterSpacing = 0.05f }
                    val headerSubPaint = Paint().apply { color = AndroidColor.parseColor("#BDC3C7"); textSize = 10f }
                    canvas.drawText(settings.name.uppercase(), 40f, 45f, headerTextPaint)
                    canvas.drawText("${settings.address} • Telp: ${settings.phone}", 40f, 65f, headerSubPaint)
                    canvas.drawText("SALES REPORT • LAST 30 DAYS", 40f, 85f, Paint().apply { color = AndroidColor.WHITE; textSize = 12f; isFakeBoldText = true })
                    y = 130f
                    canvas.drawText(dateRangeStr, 40f, y, subTitlePaint)
                    y += 20f
                    canvas.drawRoundRect(40f, y, 555f, y + 55f, 5f, 5f, Paint().apply { color = AndroidColor.parseColor("#F8F9FA"); style = Paint.Style.FILL })
                    canvas.drawRoundRect(40f, y, 555f, y + 55f, 5f, 5f, Paint().apply { color = AndroidColor.parseColor("#DEE2E6"); style = Paint.Style.STROKE; strokeWidth = 1f })
                    val sy = y + 20f
                    canvas.drawText("TRANSACTIONS", 55f, sy, subTitlePaint)
                    canvas.drawText("$totalSales", 55f, sy + 18f, boldTextPaint)
                    canvas.drawText("TOTAL DISCOUNTS", 200f, sy, subTitlePaint)
                    canvas.drawText(CurrencyFormatter.formatRupiah(totalDiscount), 200f, sy + 18f, boldTextPaint)
                    canvas.drawText("NET REVENUE", 380f, sy, subTitlePaint)
                    canvas.drawText(CurrencyFormatter.formatRupiah(totalRevenue), 380f, sy + 18f, Paint(boldTextPaint).apply { color = AndroidColor.parseColor("#27AE60"); textSize = 12f })
                    y += 85f
                } else {
                    canvas.drawText("${settings.name.uppercase()} - SALES REPORT (Part ${pageIndex + 1})", 40f, y, boldTextPaint)
                    y += 12f
                    canvas.drawLine(40f, y, 555f, y, linePaint)
                    y += 20f
                }
                
                canvas.drawRect(40f, y, 555f, y + 22f, Paint().apply { color = AndroidColor.parseColor("#ECF0F1"); style = Paint.Style.FILL })
                val ty = y + 15f
                val hPaint = Paint(boldTextPaint).apply { textSize = 9f; color = AndroidColor.parseColor("#34495E") }
                canvas.drawText("TXN ID / TIMESTAMP", 48f, ty, hPaint)
                canvas.drawText("CASHIER", 190f, ty, hPaint)
                canvas.drawText("PAYMENT", 290f, ty, hPaint)
                canvas.drawText("TOTAL NET", 470f, ty, hPaint)
                y += 22f
                
                for (txn in pageItems) {
                    canvas.drawText(txn.id, 48f, y + 14f, boldTextPaint)
                    canvas.drawText(transactionFormat.format(Date(txn.timestamp)), 48f, y + 26f, subTitlePaint)
                    canvas.drawText(txn.cashierName.uppercase(), 190f, y + 14f, textPaint)
                    canvas.drawText(txn.paymentMethod, 290f, y + 14f, textPaint)
                    canvas.drawText(CurrencyFormatter.formatRupiah(txn.total), 470f, y + 14f, boldTextPaint)
                    y += 34f
                    
                    try {
                        val itemsArr = JSONArray(txn.itemsJson)
                        val detailPaint = Paint().apply { color = AndroidColor.parseColor("#7F8C8D"); textSize = 8.5f }
                        var itemsStr = "• "
                        for (i in 0 until itemsArr.length()) {
                            val obj = itemsArr.getJSONObject(i)
                            itemsStr += "${obj.optString("name", "Item")} (x${obj.optInt("quantity", 0)}), "
                        }
                        if (itemsStr.endsWith(", ")) itemsStr = itemsStr.substring(0, itemsStr.length - 2)
                        
                        if (itemsStr.length > 105) {
                            canvas.drawText(itemsStr.substring(0, 105), 55f, y, detailPaint)
                            y += 10f
                            canvas.drawText("  " + itemsStr.substring(105).take(102), 55f, y, detailPaint)
                        } else {
                            canvas.drawText(itemsStr, 55f, y, detailPaint)
                        }
                        
                        if (txn.discount > 0) {
                            y += 12f
                            canvas.drawText("Discount: -Rp ${txn.discount.toInt()}", 55f, y, Paint(detailPaint).apply { color = AndroidColor.RED })
                        }
                    } catch (e: Exception) {
                        canvas.drawText("• Error parsing transaction details", 55f, y, textPaint)
                    }
                    y += 16f
                    canvas.drawLine(40f, y, 555f, y, Paint().apply { color = AndroidColor.parseColor("#EEEEEE"); strokeWidth = 0.5f })
                    y += 4f
                }
                val footerPaint = Paint().apply { color = AndroidColor.parseColor("#95A5A6"); textSize = 8f }
                canvas.drawText("Page ${pageIndex + 1} of ${chunks.size}", 500f, 820f, footerPaint)
                canvas.drawText("Generated by KomaRasa POS Cloud System • ${transactionFormat.format(Date())}", 40f, 820f, footerPaint)
                pdfDocument.finishPage(page)
            }
            
            val file = File(context.cacheDir, "KomaRasa_Laporan_Sales_30_Hari.pdf")
            val out = FileOutputStream(file)
            pdfDocument.writeTo(out)
            out.close()
            return file
        } catch (e: Exception) {
            return null
        } finally {
            pdfDocument.close()
        }
    }

    private fun sharePdfFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Laporan PDF").apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
        } catch (e: Exception) {}
    }
}
