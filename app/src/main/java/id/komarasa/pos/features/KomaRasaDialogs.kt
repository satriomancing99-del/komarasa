package id.komarasa.pos.features

import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.pos.CheckoutViewModel
import id.komarasa.pos.features.pos.ReceiptPreviewDialog
import id.komarasa.pos.features.products.ProductViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.features.settings.SettingsViewModel
import id.komarasa.pos.features.transactions.TransactionViewModel

@Composable
fun RoleErrorDialog(
    msg: String,
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    transactionViewModel: TransactionViewModel,
    settingsViewModel: SettingsViewModel,
    backupViewModel: BackupViewModel
) {
    val clearAll = {
        authViewModel.clearRoleError()
        productViewModel.clearRoleError()
        transactionViewModel.clearRoleError()
        settingsViewModel.clearRoleError()
        backupViewModel.clearRoleError()
    }
    AlertDialog(
        onDismissRequest = clearAll,
        modifier = Modifier.testTag("role_error_dialog"),
        title = { Text("Akses Ditolak", fontWeight = FontWeight.Bold) },
        text = { Text(msg) },
        confirmButton = {
            Button(onClick = clearAll) { Text("OK") }
        }
    )
}

@Composable
fun CheckoutErrorDialog(
    msg: String,
    checkoutViewModel: CheckoutViewModel
) {
    AlertDialog(
        onDismissRequest = { checkoutViewModel.clearCheckoutError() },
        modifier = Modifier.testTag("checkout_error_dialog"),
        title = { Text("Gagal Checkout", fontWeight = FontWeight.Bold) },
        text = { Text(msg) },
        confirmButton = {
            Button(onClick = { checkoutViewModel.clearCheckoutError() }) { Text("OK") }
        }
    )
}

@Composable
fun AppReceiptPreviewDialogs(
    checkoutViewModel: CheckoutViewModel,
    transactionViewModel: TransactionViewModel,
    context: Context,
    checkAndRequestBluetoothPermissions: (onGranted: () -> Unit) -> Unit
) {
    val checkoutReceipt by checkoutViewModel.printStatusState.collectAsStateWithLifecycle()
    
    checkoutViewModel.showReceiptReceiptText?.let { text ->
        ReceiptPreviewDialog(
            receiptText = text,
            printStatus = checkoutReceipt,
            onPrint = {
                checkAndRequestBluetoothPermissions {
                    checkoutViewModel.triggerPhysicalBluetoothPrint(context)
                }
            },
            onDismiss = { checkoutViewModel.showReceiptReceiptText = null }
        )
    }
    
    transactionViewModel.showReceiptReceiptText?.let { text ->
        ReceiptPreviewDialog(
            receiptText = text,
            printStatus = "IDLE",
            onPrint = {
                checkAndRequestBluetoothPermissions {
                    // Physical re-printing on older items logic omitted or placeholder
                }
            },
            onDismiss = { transactionViewModel.showReceiptReceiptText = null }
        )
    }
}
