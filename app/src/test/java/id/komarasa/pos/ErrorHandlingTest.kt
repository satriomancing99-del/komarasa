package id.komarasa.pos

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.User
import id.komarasa.pos.security.PinHasher
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.util.ErrorMapper
import id.komarasa.pos.util.ResultState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.FileNotFoundException
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ErrorHandlingTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var authViewModel: AuthViewModel
    private lateinit var backupViewModel: BackupViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        try {
            Dispatchers.setMain(testDispatcher)
        } catch (e: IllegalStateException) {
            // Already set
        }
        context = ApplicationProvider.getApplicationContext()
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) dbFile.delete()
        db = AppDatabase.getDatabase(context)
        
        val app = ApplicationProvider.getApplicationContext<Application>()
        authViewModel = AuthViewModel(app)
        backupViewModel = BackupViewModel(app)
    }

    @After
    fun tearDown() {
        AppDatabase.closeDatabase()
        if (::context.isInitialized) {
            val dbFile = context.getDatabasePath("komarasa_pos_db")
            if (dbFile.exists()) dbFile.delete()
        }
        try {
            Dispatchers.resetMain()
        } catch (e: IllegalStateException) {
            // Already reset
        }
    }

    private suspend fun registerAndLogin(username: String, role: String, pin: String) {
        val salt = PinHasher.generateSalt()
        val hashedPin = PinHasher.hashPin(pin, salt)
        val user = User(username = username, role = role, passwordHash = hashedPin, salt = salt)
        db.userDao().insertUser(user)
        val success = authViewModel.selectUserRole(username, pin)
        assertTrue("Login failed for $username", success)
    }

    private suspend fun waitForCondition(timeoutMs: Long = 5000, condition: suspend () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!condition() && System.currentTimeMillis() - start < timeoutMs) {
            delay(20)
        }
    }

    @Test
    fun testErrorMapperTranslations() {
        assertEquals("File tidak ditemukan atau tidak dapat diakses.", ErrorMapper.toFriendlyMessage(FileNotFoundException("File not found")))
        assertEquals("Gagal menulis data. Penyimpanan database penuh.", ErrorMapper.toFriendlyMessage(android.database.sqlite.SQLiteException("database disk image is malformed or disk full")))
        assertEquals("Penyimpanan penuh. Silakan bersihkan ruang penyimpanan perangkat Anda.", ErrorMapper.toFriendlyMessage(IOException("ENOSPC (No space left on device)")))
        assertEquals("Koneksi ke printer habis waktu (timeout). Silakan coba lagi.", ErrorMapper.toFriendlyMessage(IOException("Printer connection timed out")))
        assertEquals("Akses ditolak. Aplikasi membutuhkan izin (permission) yang belum diberikan.", ErrorMapper.toFriendlyMessage(SecurityException("Permission denied")))
        assertEquals("Terjadi kesalahan sistem. Silakan hubungi admin.", ErrorMapper.toFriendlyMessage(Exception("Some weird crash")))
    }

    @Test
    fun testBackupErrorShieldingAndResultStates() = runBlocking {
        registerAndLogin("admin1", "ADMIN", "654321")
        val invalidUri = Uri.parse("content://invalid/path/to/backup.db")

        var finished = false
        backupViewModel.backupDatabase(context, invalidUri, "ADMIN", {}) { success, msg ->
            assertFalse(success)
            assertTrue(msg.contains("tidak") || msg.contains("Gagal") || msg.contains("Akses"))
            finished = true
        }

        waitForCondition { finished }
        assertTrue(finished)
        
        val state = backupViewModel.backupState
        assertTrue(state is ResultState.Error)
        assertTrue((state as ResultState.Error).message.isNotEmpty())
    }

    @Test
    fun testRestoreErrorShieldingAndResultStates() = runBlocking {
        registerAndLogin("admin1", "ADMIN", "654321")
        val invalidUri = Uri.parse("content://invalid/path/to/restore.db")

        var finished = false
        backupViewModel.restoreDatabase(context, invalidUri, "ADMIN", {}) { success, _ ->
            assertFalse(success)
            finished = true
        }

        waitForCondition { finished }
        assertTrue(finished)
        assertTrue(backupViewModel.restoreState is ResultState.Error)
    }
}
