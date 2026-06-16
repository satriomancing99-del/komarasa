package id.komarasa.pos.features.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun ReceiptPreviewDialog(
    receiptText: String,
    printStatus: String,
    onPrint: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("virtual_receipt_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(8.dp)
                        .background(Color.Gray, shape = RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .background(Color(0xFFFCFCFC))
                        .border(1.dp, Color.LightGray)
                        .padding(12.dp)
                ) {
                    val lines = receiptText.split("\n")
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(lines.size) { index ->
                            val line = lines[index]
                            if (line.isBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                            } else if (line.trim().matches(Regex("^[-=]+$"))) {
                                val isDouble = line.contains("=")
                                HorizontalDivider(
                                    color = Color.LightGray,
                                    thickness = if (isDouble) 2.dp else 1.dp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                val trimmedLine = line.trim()
                                val parts = trimmedLine.split(Regex("\\s{3,}"))
                                if (parts.size == 2 && !line.contains("VIRTUAL THERMAL PAPER")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = parts[0].trim(),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = parts[1].trim(),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            color = Color.Black
                                        )
                                    }
                                } else {
                                    val isCentered = line.startsWith(" ")
                                    Text(
                                        text = trimmedLine,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp,
                                        textAlign = if (isCentered) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Left,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                if (printStatus != "IDLE" && printStatus.isNotEmpty()) {
                    val statusText = when(printStatus) {
                        "PRINTING" -> "Sedang mencetak..."
                        "SUKSES" -> "Cetak sukses!"
                        "GAGAL" -> "Cetak gagal!"
                        "PRINTER_NOT_FOUND" -> "Printer tidak ditemukan (Periksa pairing/MAC)!"
                        "PERMISSION_DITOLAK" -> "Akses Bluetooth ditolak!"
                        else -> printStatus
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
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = onPrint,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                        modifier = Modifier.weight(1f).padding(end = 4.dp).testTag("dialog_print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Print")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print", fontSize = 22.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B7280), contentColor = Color.White),
                        modifier = Modifier.weight(1f).padding(start = 4.dp).testTag("dialog_close_btn")
                    ) {
                        Text("Done", fontSize = 22.sp)
                    }
                }
            }
        }
    }
}
