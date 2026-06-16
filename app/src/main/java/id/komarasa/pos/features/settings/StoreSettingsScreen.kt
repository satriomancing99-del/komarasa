package id.komarasa.pos.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.User
import id.komarasa.pos.features.products.ProductViewModel

@Composable
fun StoreSettingsScreen(
    viewModel: SettingsViewModel,
    backupViewModel: BackupViewModel,
    productViewModel: ProductViewModel,
    settings: StoreSettings,
    currentUser: User?,
    primaryColor: Color,
    checkAndRequestBluetoothPermissions: (onGranted: () -> Unit) -> Unit
) {
    var name by remember(settings) { mutableStateOf(settings.name) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var phone by remember(settings) { mutableStateOf(settings.phone) }
    var taxRate by remember(settings) { mutableStateOf(settings.taxRate.toString()) }
    var recHeader by remember(settings) { mutableStateOf(settings.receiptHeader) }
    var recFooter by remember(settings) { mutableStateOf(settings.receiptFooter) }
    var printerMac by remember(settings) { mutableStateOf(settings.printerMacAddress) }
    var autoLockMinutes by remember(settings) { mutableStateOf(settings.autoLockTimeoutMinutes) }

    val syncLogs by viewModel.syncLogs.collectAsStateWithLifecycle()
    val darkCoffeeColor = Color(0xFF111827)
    val userRole = currentUser?.role ?: "GUEST"
    val username = currentUser?.username ?: ""

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column {
                Text("KomaRasa System Settings", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = darkCoffeeColor)
                Text("Manage store info, Bluetooth printers, and system-wide receipt settings.", fontSize = 17.sp, color = Color(0xFF4B5563))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Store Details & Profiles", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = darkCoffeeColor)
                    OutlinedTextField(
                        value = name, onValueChange = { name = it }, label = { Text("Store Name") },
                        modifier = Modifier.fillMaxWidth().testTag("store_name_input")
                    )
                    OutlinedTextField(
                        value = address, onValueChange = { address = it }, label = { Text("Physical Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = phone, onValueChange = { phone = it }, label = { Text("Telephone Number") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = taxRate, onValueChange = { taxRate = it }, label = { Text("Gov Tax Rate (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Receipt Printed Format", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = darkCoffeeColor)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = recHeader, onValueChange = { recHeader = it }, label = { Text("Header Greeting Note") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recFooter, onValueChange = { recFooter = it }, label = { Text("Footer Farewell Word") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            CategorySettingsCard(productViewModel = productViewModel, userRole = userRole, primaryColor = primaryColor)
        }

        item {
            BluetoothPrinterCard(
                viewModel = viewModel, printerMac = printerMac, onPrinterMacChange = { printerMac = it },
                primaryColor = primaryColor, checkAndRequestBluetoothPermissions = checkAndRequestBluetoothPermissions
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("security_settings_card"),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Session Security & Protection", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = darkCoffeeColor)
                    Text("Configure automatic terminal locking duration to secure active sessions from intruders.", fontSize = 17.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Auto-Lock Timeout Duration:", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Disabled", 1 to "1 Min", 5 to "5 Mins", 15 to "15 Mins", 30 to "30 Mins").forEach { opt ->
                            val isSelected = autoLockMinutes == opt.first
                            Box(
                                modifier = Modifier.weight(1f)
                                    .background(if (isSelected) primaryColor else Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) primaryColor else Color.LightGray, RoundedCornerShape(8.dp))
                                    .clickable { autoLockMinutes = opt.first }.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = opt.second, color = if (isSelected) Color.White else Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val rate = taxRate.toDoubleOrNull() ?: 10.0
                    viewModel.saveStoreSettings(name, address, phone, rate, recHeader, recFooter, printerMac, autoLockMinutes, userRole, username)
                },
                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("save_settings_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White)
            ) {
                Text("Save All Settings", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }
        }

        item {
            DataManagementCard(viewModel = backupViewModel, userRole = userRole, primaryColor = primaryColor, onLogAdded = { viewModel.addLog(it) })
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9F9)),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("System & Printing Activity Logs", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = darkCoffeeColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (syncLogs.isEmpty()) {
                        Text("No logs listed yet.", fontSize = 19.sp, color = Color.Gray)
                    } else {
                        syncLogs.take(5).forEach { log ->
                            Text(log, fontSize = 19.sp, fontFamily = FontFamily.Monospace, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}
