package id.komarasa.pos.features.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.util.ResultState

@Composable
fun DataManagementCard(
    viewModel: BackupViewModel,
    userRole: String,
    primaryColor: Color,
    onLogAdded: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }

    val exportProductsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.exportToCsv(context, it, userRole, "products", onLogAdded) { _, m -> Toast.makeText(context, m, Toast.LENGTH_SHORT).show() } }
    }

    val exportTransactionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.exportToCsv(context, it, userRole, "transactions", onLogAdded) { _, m -> Toast.makeText(context, m, Toast.LENGTH_SHORT).show() } }
    }

    val exportDailyReportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.exportToCsv(context, it, userRole, "daily", onLogAdded) { _, m -> Toast.makeText(context, m, Toast.LENGTH_SHORT).show() } }
    }

    val exportMonthlyReportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.exportToCsv(context, it, userRole, "monthly", onLogAdded) { _, m -> Toast.makeText(context, m, Toast.LENGTH_SHORT).show() } }
    }

    val backupDbLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        uri?.let { viewModel.backupDatabase(context, it, userRole, onLogAdded) { _, m -> Toast.makeText(context, m, Toast.LENGTH_SHORT).show() } }
    }

    val restoreDbLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            selectedRestoreUri = it
            showRestoreConfirmDialog = true
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().testTag("data_management_card"),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Data Management (Backup, Restore & Export)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = primaryColor)
            Text("Export active catalog products or transaction logs to CSV, and manage database backup or recovery files.", fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { exportProductsLauncher.launch("products_backup_${System.currentTimeMillis()}.csv") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("export_products_btn")
                ) {
                    Text("Export Products (CSV)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { exportTransactionsLauncher.launch("transactions_backup_${System.currentTimeMillis()}.csv") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("export_transactions_btn")
                ) {
                    Text("Export Transactions (CSV)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { exportDailyReportLauncher.launch("daily_sales_report_${System.currentTimeMillis()}.csv") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("export_daily_report_btn")
                ) {
                    Text("Export Daily Report (CSV)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { exportMonthlyReportLauncher.launch("monthly_sales_report_${System.currentTimeMillis()}.csv") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("export_monthly_report_btn")
                ) {
                    Text("Export Monthly Report (CSV)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { backupDbLauncher.launch("komarasa_pos_backup_${System.currentTimeMillis()}.db") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("backup_db_btn")
                ) {
                    Text("Backup Database", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Button(
                    onClick = { restoreDbLauncher.launch(arrayOf("*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.weight(1f).height(38.dp).testTag("restore_db_btn")
                ) {
                    Text("Restore Database", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

    if (showRestoreConfirmDialog && selectedRestoreUri != null) {
        AlertDialog(
            onDismissRequest = {
                showRestoreConfirmDialog = false
                selectedRestoreUri = null
            },
            title = {
                Text("Konfirmasi Pemulihan Database", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text(
                    "Apakah Anda yakin ingin memulihkan database? Tindakan ini akan menghapus seluruh data yang ada saat ini dan memulihkan data dari file backup. Aplikasi akan dimulai ulang otomatis.",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = selectedRestoreUri!!
                        showRestoreConfirmDialog = false
                        selectedRestoreUri = null
                        viewModel.restoreDatabase(context, uri, userRole, onLogAdded) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            if (success) {
                                val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Ya, Pulihkan", fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirmDialog = false
                        selectedRestoreUri = null
                    }
                ) {
                    Text("Batal", fontSize = 13.sp)
                }
            }
        )
    }
}
