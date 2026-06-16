package id.komarasa.pos.features

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.User
import id.komarasa.pos.features.auditlog.AuditLogScreen
import id.komarasa.pos.features.auditlog.AuditLogViewModel
import id.komarasa.pos.features.auth.*
import id.komarasa.pos.features.pos.*
import id.komarasa.pos.features.products.AddProductDialog
import id.komarasa.pos.features.products.EditProductDialog
import id.komarasa.pos.features.products.ProductManagementScreen
import id.komarasa.pos.features.products.ProductViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.features.settings.SettingsViewModel
import id.komarasa.pos.features.settings.StoreSettingsScreen
import id.komarasa.pos.features.shared.RoleWarningWidget
import id.komarasa.pos.features.transactions.SalesAnalysisScreen
import id.komarasa.pos.features.transactions.TransactionHistoryScreen
import id.komarasa.pos.features.transactions.TransactionViewModel
import java.util.*

@Composable
fun KomaRasaApp(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    productViewModel: ProductViewModel,
    transactionViewModel: TransactionViewModel,
    settingsViewModel: SettingsViewModel,
    backupViewModel: BackupViewModel,
    auditLogViewModel: AuditLogViewModel
) {
    val context = LocalContext.current
    val checkAndRequestBluetoothPermissions: (onGranted: () -> Unit) -> Unit = { onGranted ->
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val connect = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT)
            val scan = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN)
            if (connect == android.content.pm.PackageManager.PERMISSION_GRANTED && scan == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                onGranted()
            }
        } else {
            onGranted()
        }
    }

    val products by productViewModel.productsFlow.collectAsStateWithLifecycle()
    val transactions by transactionViewModel.transactionsFlow.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settingsFlow.collectAsStateWithLifecycle()
    val users by authViewModel.usersFlow.collectAsStateWithLifecycle()

    var activeRoute by remember { mutableStateOf("CASHIER") }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showEditProductDialog by remember { mutableStateOf<Product?>(null) }
    var showUserPinDialog by remember { mutableStateOf<User?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val darkCoffeeColor = MaterialTheme.colorScheme.onBackground
    val warmBgColor = MaterialTheme.colorScheme.background
    val lightSandColor = MaterialTheme.colorScheme.secondaryContainer
    val successColor = Color(0xFF2E7D32)
    val alertColor = Color(0xFFC62828)

    val currentRole = authViewModel.currentUser?.role ?: "GUEST"
    val isAdmin = currentRole == "ADMIN"

    // Role, Checkout errors
    val roleError = authViewModel.roleErrorMessage
        ?: productViewModel.roleErrorMessage
        ?: transactionViewModel.roleErrorMessage
        ?: settingsViewModel.roleErrorMessage
        ?: backupViewModel.roleErrorMessage

    roleError?.let { msg ->
        RoleErrorDialog(
            msg = msg,
            authViewModel = authViewModel,
            productViewModel = productViewModel,
            transactionViewModel = transactionViewModel,
            settingsViewModel = settingsViewModel,
            backupViewModel = backupViewModel
        )
    }
    
    checkoutViewModel.checkoutErrorMessage?.let { msg ->
        CheckoutErrorDialog(msg = msg, checkoutViewModel = checkoutViewModel)
    }

    // Receipt display
    AppReceiptPreviewDialogs(
        checkoutViewModel = checkoutViewModel,
        transactionViewModel = transactionViewModel,
        context = context,
        checkAndRequestBluetoothPermissions = checkAndRequestBluetoothPermissions
    )

    if (users.isEmpty()) {
        FirstSetupScreen(viewModel = authViewModel, primaryColor = primaryColor)
    } else if (authViewModel.currentUser == null) {
        LoginScreen(viewModel = authViewModel, users = users, primaryColor = primaryColor)
    } else {
        Box(
            modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        if (event.changes.any { it.pressed }) {
                            authViewModel.recordUserActivity()
                        }
                    }
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    KomaRasaTopBar(
                        authViewModel = authViewModel, activeRoute = activeRoute,
                        onRouteChanged = { activeRoute = it }, primaryColor = primaryColor,
                        darkCoffeeColor = darkCoffeeColor, lightSandColor = lightSandColor,
                        currentRole = currentRole
                    )
                },
                bottomBar = {
                    KomaRasaBottomBar(
                        activeRoute = activeRoute, onRouteChanged = { activeRoute = it },
                        isAdmin = isAdmin, primaryColor = primaryColor, lightSandColor = lightSandColor
                    )
                },
                containerColor = warmBgColor
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    when (activeRoute) {
                        "CASHIER" -> CashierPosScreen(cartViewModel, checkoutViewModel, productViewModel, authViewModel.currentUser?.username ?: "", primaryColor, successColor, lightSandColor)
                        "PRODUCTS" -> if (isAdmin) ProductManagementScreen(productViewModel, products, currentRole, authViewModel.currentUser?.username ?: "", primaryColor, alertColor, { showAddProductDialog = true }, { showEditProductDialog = it }) else RoleWarningWidget("ADMIN", currentRole, { activeRoute = "USERS" })
                        "HISTORY" -> {
                            val startOfDay = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
                            val filteredTx = if (isAdmin) transactions else transactions.filter { it.cashierName == authViewModel.currentUser?.username && it.timestamp >= startOfDay }
                            TransactionHistoryScreen(transactionViewModel, filteredTx, authViewModel.currentUser, primaryColor, successColor, alertColor)
                        }
                        "REPORTS" -> if (isAdmin) SalesAnalysisScreen(transactions, products, primaryColor, successColor) else RoleWarningWidget("ADMIN", currentRole, { activeRoute = "USERS" })
                        "SETTINGS" -> if (isAdmin) StoreSettingsScreen(settingsViewModel, backupViewModel, productViewModel, settings, authViewModel.currentUser, primaryColor, checkAndRequestBluetoothPermissions) else RoleWarningWidget("ADMIN", currentRole, { activeRoute = "USERS" })
                        "USERS" -> UserManagementScreen(authViewModel, users, primaryColor) { showUserPinDialog = it }
                        "AUDIT" -> if (isAdmin) AuditLogScreen(auditLogViewModel, primaryColor, lightSandColor) else RoleWarningWidget("ADMIN", currentRole, { activeRoute = "USERS" })
                    }
                }
            }
        }
    }

    if (showUserPinDialog != null) {
        LoginPinDialog(user = showUserPinDialog!!, viewModel = authViewModel, onDismiss = { showUserPinDialog = null }, primaryColor = primaryColor)
    }

    if (authViewModel.isTerminalLocked) {
        SecureLockDialog(viewModel = authViewModel, alertColor = alertColor, successColor = successColor)
    }

    if (showAddProductDialog) {
        AddProductDialog(productViewModel, { showAddProductDialog = false }, currentRole, authViewModel.currentUser?.username ?: "", primaryColor, lightSandColor)
    }

    if (showEditProductDialog != null) {
        EditProductDialog(showEditProductDialog!!, productViewModel, { showEditProductDialog = null }, currentRole, authViewModel.currentUser?.username ?: "", primaryColor, lightSandColor)
    }
}
