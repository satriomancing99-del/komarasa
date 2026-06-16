package id.komarasa.pos.features.settings

import android.content.Context
import android.net.Uri
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\"")) {
            "\"$escaped\""
        } else {
            escaped
        }
    }

    suspend fun exportProductsToCsv(context: Context, uri: Uri, products: List<Product>): Unit = withContext(Dispatchers.IO) {
        val csvContent = StringBuilder()
        csvContent.append("ID,Name,Category,Price,Stock,LowStockThreshold\n")
        for (p in products) {
            csvContent.append("${p.id},${escapeCsv(p.name)},${escapeCsv(p.category)},${p.price},${p.stock},${p.lowStockThreshold}\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(csvContent.toString().toByteArray(Charsets.UTF_8))
        } ?: throw IOException("Gagal membuka output stream.")
    }

    suspend fun exportTransactionsToCsv(context: Context, uri: Uri, transactions: List<TransactionEntity>): Unit = withContext(Dispatchers.IO) {
        val csvContent = StringBuilder()
        csvContent.append("TransactionID,Timestamp,Date,CashierName,PaymentMethod,Subtotal,Discount,Tax,Total,AmountPaid,Change,ItemsJson\n")
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        for (t in transactions) {
            val dateStr = dateFormat.format(Date(t.timestamp))
            csvContent.append("${escapeCsv(t.id)},${t.timestamp},${escapeCsv(dateStr)},${escapeCsv(t.cashierName)},${escapeCsv(t.paymentMethod)},${t.subtotal},${t.discount},${t.tax},${t.total},${t.amountPaid},${t.change},${escapeCsv(t.itemsJson)}\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(csvContent.toString().toByteArray(Charsets.UTF_8))
        } ?: throw IOException("Gagal membuka output stream.")
    }

    suspend fun exportDailyReportToCsv(context: Context, uri: Uri, transactions: List<TransactionEntity>): Unit = withContext(Dispatchers.IO) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val grouped = transactions.groupBy { dateFormat.format(Date(it.timestamp)) }
        val csvContent = StringBuilder()
        csvContent.append("Date,TransactionCount,Subtotal,Discount,Tax,TotalRevenue\n")
        val sortedDates = grouped.keys.sortedDescending()
        for (date in sortedDates) {
            val txList = grouped[date] ?: continue
            csvContent.append("$date,${txList.size},${txList.sumOf { it.subtotal }},${txList.sumOf { it.discount }},${txList.sumOf { it.tax }},${txList.sumOf { it.total }}\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(csvContent.toString().toByteArray(Charsets.UTF_8))
        } ?: throw IOException("Gagal membuka output stream.")
    }

    suspend fun exportMonthlyReportToCsv(context: Context, uri: Uri, transactions: List<TransactionEntity>): Unit = withContext(Dispatchers.IO) {
        val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val grouped = transactions.groupBy { dateFormat.format(Date(it.timestamp)) }
        val csvContent = StringBuilder()
        csvContent.append("Month,TransactionCount,Subtotal,Discount,Tax,TotalRevenue\n")
        val sortedMonths = grouped.keys.sortedDescending()
        for (month in sortedMonths) {
            val txList = grouped[month] ?: continue
            csvContent.append("$month,${txList.size},${txList.sumOf { it.subtotal }},${txList.sumOf { it.discount }},${txList.sumOf { it.tax }},${txList.sumOf { it.total }}\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(csvContent.toString().toByteArray(Charsets.UTF_8))
        } ?: throw IOException("Gagal membuka output stream.")
    }
}
