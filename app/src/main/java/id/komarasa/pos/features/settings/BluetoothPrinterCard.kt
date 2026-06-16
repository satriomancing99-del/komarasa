package id.komarasa.pos.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BluetoothPrinterCard(
    viewModel: SettingsViewModel,
    printerMac: String,
    onPrinterMacChange: (String) -> Unit,
    primaryColor: Color,
    checkAndRequestBluetoothPermissions: (onGranted: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val scannedDevices by viewModel.scannedDevices.collectAsStateWithLifecycle()
    val printStatus by viewModel.printStatusState.collectAsStateWithLifecycle()
    val darkCoffeeColor = Color(0xFF111827)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Print, contentDescription = "Bluetooth", tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bluetooth Printer Integration", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = darkCoffeeColor)
                }
                
                Button(
                    onClick = {
                        checkAndRequestBluetoothPermissions {
                            viewModel.startBluetoothScan(context)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp).testTag("scan_printers_btn"),
                    enabled = !isScanning
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Loading...", fontSize = 22.sp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Load", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Load Paired Printers", fontSize = 22.sp)
                    }
                }
            }
            
            Text(
                "Manage communication streams to physical ESC/POS bluetooth receipt devices.",
                fontSize = 17.sp,
                color = Color(0xFF4B5563)
            )

            OutlinedTextField(
                value = printerMac,
                onValueChange = onPrinterMacChange,
                label = { Text("Selected MAC Address") },
                placeholder = { Text("e.g. 00:11:22:33:44:55") },
                textStyle = LocalTextStyle.current.copy(fontSize = 22.sp, color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedLabelColor = primaryColor,
                    unfocusedLabelColor = Color.DarkGray
                ),
                modifier = Modifier.fillMaxWidth().testTag("printer_mac_input")
            )

            if (scannedDevices.isNotEmpty()) {
                Text("Paired Bluetooth Printers:", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scannedDevices.forEach { dev ->
                        val isSelected = printerMac == dev.second
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) Color(0xFFDBEAFE) else Color(0xFFF3F4F6), RoundedCornerShape(20.dp))
                                .border(1.dp, if (isSelected) Color(0xFF3B82F6) else Color(0xFFE5E7EB), RoundedCornerShape(20.dp))
                                .clickable { onPrinterMacChange(dev.second) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = dev.first, 
                                fontSize = 22.sp, 
                                fontWeight = FontWeight.SemiBold, 
                                color = if (isSelected) Color(0xFF1E40AF) else Color(0xFF374151)
                            )
                        }
                    }
                }
            } else {
                Text(
                    "Status: No paired printer devices found. Check if Bluetooth is enabled and grant connect permissions.",
                    fontSize = 19.sp,
                    color = Color(0xFF6B7280)
                )
            }

            Button(
                onClick = {
                    checkAndRequestBluetoothPermissions {
                        viewModel.testBluetoothPrinterConnection(context, printerMac)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(36.dp).testTag("printer_test_btn")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Test Print", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Send Test Receipt Scroll", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            if (printStatus != "IDLE") {
                val statusText = when(printStatus) {
                    "PRINTING" -> "Sedang mencetak..."
                    "SUKSES" -> "Cetak sukses!"
                    "GAGAL" -> "Cetak gagal!"
                    "PRINTER_NOT_FOUND" -> "Printer tidak ditemukan (Periksa pairing/MAC)!"
                    "PERMISSION_DITOLAK" -> "Akses Bluetooth ditolak!"
                    else -> ""
                }
                val statusColor = when(printStatus) {
                    "SUKSES" -> Color(0xFF10B981)
                    "PRINTING" -> Color(0xFF3B82F6)
                    else -> Color.Red
                }
                Text(
                    text = statusText,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
