package id.komarasa.pos.features.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.User
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.repository.PosRepository
import id.komarasa.pos.security.PinHasher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository
    val usersFlow: StateFlow<List<User>>
    var currentUser by mutableStateOf<User?>(null)
        private set
    var loginErrorMsg by mutableStateOf<String?>(null)
        private set
    var roleErrorMessage by mutableStateOf<String?>(null)
        private set
    var isTerminalLocked by mutableStateOf(false)
    private var lastUserActivityMillis = mutableStateOf(System.currentTimeMillis())

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(), database.transactionDao(), database.storeSettingsDao(),
            database.userDao(), database.categoryDao(), database.auditLogDao()
        )
        usersFlow = repository.allUsers.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
        
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(5000)
                val timeoutMin = repository.getSettings().autoLockTimeoutMinutes
                if (timeoutMin > 0 && !isTerminalLocked && currentUser != null) {
                    val inactiveDurationMs = System.currentTimeMillis() - lastUserActivityMillis.value
                    if (inactiveDurationMs >= timeoutMin * 60 * 1000) {
                        isTerminalLocked = true
                        repository.insertAuditLog(
                            AuditLog(
                                timestamp = System.currentTimeMillis(),
                                userId = currentUser?.id, username = currentUser?.username,
                                role = currentUser?.role, eventType = "TERMINAL_AUTO_LOCK",
                                description = "Terminal locked automatically due to $timeoutMin mins of inactivity."
                            )
                        )
                    }
                }
            }
        }
    }

    fun recordUserActivity() {
        val now = System.currentTimeMillis()
        if (now - lastUserActivityMillis.value > 1000) {
            lastUserActivityMillis.value = now
        }
    }

    fun lockTerminal() {
        isTerminalLocked = true
    }

    fun unlockTerminal(pin: String): Boolean {
        val user = currentUser ?: return true
        val correct = PinHasher.verifyPin(pin, user.salt, user.passwordHash)
        return if (correct) {
            isTerminalLocked = false
            recordUserActivity()
            true
        } else false
    }

    fun clearRoleError() { roleErrorMessage = null }

    suspend fun selectUserRole(username: String, pin: String): Boolean {
        val user = repository.getUserByUsername(username)
        val correct = user != null && PinHasher.verifyPin(pin, user.salt, user.passwordHash)
        return if (correct) {
            currentUser = user
            loginErrorMsg = null
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(), userId = user!!.id,
                    username = user.username, role = user.role, eventType = "LOGIN_SUCCESS",
                    description = "User '${user.username}' logged in successfully."
                )
            )
            true
        } else {
            loginErrorMsg = "Invalid PIN. Please try again."
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(), userId = null, username = null, role = null,
                    eventType = "LOGIN_FAILED", description = "Failed login attempt for username '$username'."
                )
            )
            false
        }
    }

    fun logout(): kotlinx.coroutines.Job? {
        val user = currentUser
        val job = if (user != null) {
            viewModelScope.launch {
                repository.insertAuditLog(
                    AuditLog(
                        timestamp = System.currentTimeMillis(), userId = user.id,
                        username = user.username, role = user.role, eventType = "LOGOUT",
                        description = "User '${user.username}' logged out."
                    )
                )
            }
        } else null
        currentUser = null
        return job
    }

    fun updateUserPin(userId: Int, newPin: String): kotlinx.coroutines.Job {
        val user = currentUser ?: run {
            roleErrorMessage = "Akses Ditolak: Silakan login terlebih dahulu."
            return viewModelScope.launch {}
        }
        if (user.role != "ADMIN" && user.id != userId) {
            roleErrorMessage = "Akses Ditolak: Anda hanya dapat mengubah PIN Anda sendiri."
            return viewModelScope.launch {}
        }
        if (newPin.length < 6 || !newPin.all { it.isDigit() }) return viewModelScope.launch {}
        return viewModelScope.launch {
            val targetUser = usersFlow.value.find { it.id == userId } ?: return@launch
            if (user.role != "ADMIN" && targetUser.role == "ADMIN") {
                roleErrorMessage = "Akses Ditolak: Anda tidak dapat mengubah PIN milik Admin."
                return@launch
            }
            val newSalt = PinHasher.generateSalt()
            val hashedPin = PinHasher.hashPin(newPin, newSalt)
            repository.insertUser(targetUser.copy(passwordHash = hashedPin, salt = newSalt))
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(), userId = user.id, username = user.username,
                    role = user.role, eventType = "PIN_CHANGE", description = "PIN updated for user '${targetUser.username}'."
                )
            )
        }
    }

    fun registerUser(username: String, role: String, pin: String, onResult: (Boolean, String?) -> Unit) {
        if (usersFlow.value.isNotEmpty() && currentUser?.role != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mendaftarkan staff."
            onResult(false, "Akses Ditolak.")
            return
        }
        val trimmed = username.trim()
        if (trimmed.isEmpty() || pin.isEmpty() || pin.length < 6 || !pin.all { it.isDigit() }) {
            onResult(false, "Invalid username or PIN.")
            return
        }
        viewModelScope.launch {
            if (repository.getUserByUsername(trimmed) != null) {
                onResult(false, "Username already exists.")
                return@launch
            }
            val salt = PinHasher.generateSalt()
            repository.insertUser(User(username = trimmed, role = role, passwordHash = PinHasher.hashPin(pin, salt), salt = salt))
            onResult(true, null)
        }
    }
}
