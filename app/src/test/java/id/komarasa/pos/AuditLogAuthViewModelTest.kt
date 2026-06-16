package id.komarasa.pos

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.User
import id.komarasa.pos.security.PinHasher
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.auditlog.AuditLogViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AuditLogAuthViewModelTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var authViewModel: AuthViewModel
    private lateinit var auditLogViewModel: AuditLogViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) {
            dbFile.delete()
        }
        db = AppDatabase.getDatabase(context)
        val app = ApplicationProvider.getApplicationContext<Application>()
        authViewModel = AuthViewModel(app)
        auditLogViewModel = AuditLogViewModel(app)
    }

    @After
    fun tearDown() {
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) {
            dbFile.delete()
        }
        Dispatchers.resetMain()
    }

    private suspend fun registerAndLogin(username: String, role: String, pin: String): User {
        val salt = PinHasher.generateSalt()
        val hashedPin = PinHasher.hashPin(pin, salt)
        val user = User(username = username, role = role, passwordHash = hashedPin, salt = salt)
        db.userDao().insertUser(user)
        val success = authViewModel.selectUserRole(username, pin)
        assertTrue("Login failed for $username", success)
        return db.userDao().getUserByUsername(username)!!
    }

    private suspend fun waitForCondition(timeoutMs: Long = 5000, condition: suspend () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!condition() && System.currentTimeMillis() - start < timeoutMs) {
            delay(20)
        }
    }

    @Test
    fun testLoginAndLogoutLogging() {
        runBlocking {
            val user = registerAndLogin("admin_login_test", "ADMIN", "111111")
            
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "LOGIN_SUCCESS" } }
            var logs = auditLogViewModel.auditLogsFlow.value
            val loginSuccessLog = logs.find { it.eventType == "LOGIN_SUCCESS" }
            assertNotNull(loginSuccessLog)
            assertEquals("admin_login_test", loginSuccessLog!!.username)
            assertEquals("ADMIN", loginSuccessLog.role)
            assertEquals(user.id, loginSuccessLog.userId)

            authViewModel.selectUserRole("admin_login_test", "wrong_pin")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "LOGIN_FAILED" } }
            logs = auditLogViewModel.auditLogsFlow.value
            val loginFailedLog = logs.find { it.eventType == "LOGIN_FAILED" }
            assertNotNull(loginFailedLog)
            assertTrue(loginFailedLog!!.description.contains("admin_login_test"))

            authViewModel.logout()
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "LOGOUT" } }
            logs = auditLogViewModel.auditLogsFlow.value
            val logoutLog = logs.find { it.eventType == "LOGOUT" }
            assertNotNull(logoutLog)
            assertEquals("admin_login_test", logoutLog!!.username)
        }
    }

    @Test
    fun testPinChangeLogging() {
        runBlocking {
            val user = registerAndLogin("admin_pin_test", "ADMIN", "666666")

            authViewModel.updateUserPin(user.id, "654321")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "PIN_CHANGE" } }

            val logs = auditLogViewModel.auditLogsFlow.value
            val pinLog = logs.find { it.eventType == "PIN_CHANGE" }
            assertNotNull(pinLog)
            assertTrue(pinLog!!.description.contains("admin_pin_test"))
        }
    }
}
