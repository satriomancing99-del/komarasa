package id.komarasa.pos.features.settings

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.repository.PosRepository
import id.komarasa.pos.util.ErrorMapper
import id.komarasa.pos.util.ResultState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

class BackupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    val productsFlow: StateFlow<List<Product>>
    val transactionsFlow: StateFlow<List<TransactionEntity>>

    var backupState by mutableStateOf<ResultState<Unit>>(ResultState.Idle)
    var restoreState by mutableStateOf<ResultState<Unit>>(ResultState.Idle)
    var exportState by mutableStateOf<ResultState<Unit>>(ResultState.Idle)
    var roleErrorMessage by mutableStateOf<String?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(), database.transactionDao(), database.storeSettingsDao(),
            database.userDao(), database.categoryDao(), database.auditLogDao()
        )
        productsFlow = repository.allProducts.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
        transactionsFlow = repository.allTransactions.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
    }

    fun clearBackupState() { backupState = ResultState.Idle }
    fun clearRestoreState() { restoreState = ResultState.Idle }
    fun clearExportState() { exportState = ResultState.Idle }
    fun clearRoleError() { roleErrorMessage = null }

    fun exportToCsv(context: Context, uri: Uri, userRole: String, type: String, onLog: (String) -> Unit, onFinish: (Boolean, String) -> Unit): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mengekspor data."
            onFinish(false, roleErrorMessage!!)
            return viewModelScope.launch {}
        }
        exportState = ResultState.Loading
        return viewModelScope.launch {
            try {
                when (type) {
                    "products" -> CsvExporter.exportProductsToCsv(context, uri, productsFlow.value)
                    "transactions" -> CsvExporter.exportTransactionsToCsv(context, uri, transactionsFlow.value)
                    "daily" -> CsvExporter.exportDailyReportToCsv(context, uri, transactionsFlow.value)
                    "monthly" -> CsvExporter.exportMonthlyReportToCsv(context, uri, transactionsFlow.value)
                }
                onLog("$type exported to CSV successfully.")
                exportState = ResultState.Success(Unit)
                onFinish(true, "Data $type berhasil diekspor.")
            } catch (e: Exception) {
                val msg = ErrorMapper.toFriendlyMessage(e)
                onLog("CSV $type Export error: $msg")
                exportState = ResultState.Error(msg, e)
                onFinish(false, msg)
            }
        }
    }

    fun backupDatabase(context: Context, uri: Uri, userRole: String, onLog: (String) -> Unit, onFinish: (Boolean, String) -> Unit): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mencadangkan database."
            backupState = ResultState.Error(roleErrorMessage!!)
            onFinish(false, roleErrorMessage!!)
            return viewModelScope.launch {}
        }
        backupState = ResultState.Loading
        return viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    AppDatabase.checkpoint(context)
                    val dbFile = context.getDatabasePath("komarasa_pos_db")
                    if (!dbFile.exists()) throw FileNotFoundException("Database local tidak ditemukan.")
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        dbFile.inputStream().use { input -> input.copyTo(output) }
                    } ?: throw IOException("Gagal membuka output stream.")
                }
                onLog("Database backup completed successfully.")
                repository.insertAuditLog(AuditLog(timestamp = System.currentTimeMillis(), userId = null, username = "Admin", role = userRole, eventType = "DATABASE_BACKUP", description = "Database backup completed successfully. Target: $uri."))
                backupState = ResultState.Success(Unit)
                onFinish(true, "Database berhasil dicadangkan.")
            } catch (e: Exception) {
                val msg = ErrorMapper.toFriendlyMessage(e)
                onLog("Backup error: $msg")
                backupState = ResultState.Error(msg, e)
                onFinish(false, msg)
            }
        }
    }

    suspend fun validateDatabaseBackup(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "temp_validate.db")
        var db: android.database.sqlite.SQLiteDatabase? = null
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext false
            db = android.database.sqlite.SQLiteDatabase.openDatabase(tempFile.absolutePath, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY)
            val req = setOf("products", "transactions", "users", "store_settings", "categories")
            val found = mutableSetOf<String>()
            db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)?.use { cursor ->
                while (cursor.moveToNext()) { found.add(cursor.getString(0)) }
            }
            found.containsAll(req)
        } catch (e: Exception) { false } finally {
            try { db?.close() } catch (_: Exception) {}
            if (tempFile.exists()) tempFile.delete()
        }
    }

    fun restoreDatabase(context: Context, uri: Uri, userRole: String, onLog: (String) -> Unit, onFinish: (Boolean, String) -> Unit): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat memulihkan database."
            restoreState = ResultState.Error(roleErrorMessage!!)
            onFinish(false, roleErrorMessage!!)
            return viewModelScope.launch {}
        }
        restoreState = ResultState.Loading
        return viewModelScope.launch {
            val tempFile = File(context.cacheDir, "temp_restore.db")
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        tempFile.outputStream().use { output -> input.copyTo(output) }
                    } ?: throw FileNotFoundException("Gagal membuka file backup.")
                }
                if (!validateDatabaseBackup(context, uri)) throw IllegalStateException("File database tidak valid.")
                withContext(Dispatchers.IO) {
                    AppDatabase.closeDatabase()
                    val dbFile = context.getDatabasePath("komarasa_pos_db")
                    if (tempFile.copyTo(dbFile, overwrite = true).exists()) {
                        File(dbFile.path + "-wal").let { if (it.exists()) it.delete() }
                        File(dbFile.path + "-shm").let { if (it.exists()) it.delete() }
                    } else throw IOException("Gagal menyalin file database.")
                }
                val newDb = AppDatabase.getDatabase(context)
                PosRepository(newDb.productDao(), newDb.transactionDao(), newDb.storeSettingsDao(), newDb.userDao(), newDb.categoryDao(), newDb.auditLogDao()).apply {
                    insertAuditLog(AuditLog(timestamp = System.currentTimeMillis(), userId = null, username = "Admin", role = userRole, eventType = "DATABASE_RESTORE", description = "Database successfully restored from $uri."))
                }
                onLog("Database restored successfully. Restarting application...")
                restoreState = ResultState.Success(Unit)
                onFinish(true, "Database berhasil dipulihkan.")
            } catch (e: Exception) {
                val msg = ErrorMapper.toFriendlyMessage(e)
                onLog("Restore error: $msg")
                restoreState = ResultState.Error(msg, e)
                onFinish(false, msg)
            } finally {
                withContext(Dispatchers.IO) { if (tempFile.exists()) tempFile.delete() }
            }
        }
    }
}
