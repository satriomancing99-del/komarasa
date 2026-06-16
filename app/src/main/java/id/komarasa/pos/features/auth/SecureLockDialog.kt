package id.komarasa.pos.features.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun SecureLockDialog(
    viewModel: AuthViewModel,
    alertColor: Color,
    successColor: Color
) {
    var localEnteredPin by remember { mutableStateOf("") }
    var showLocalError by remember { mutableStateOf(false) }
    
    Dialog(
        onDismissRequest = { /* MUST NOT DISMISS ON CLICK OUTSIDE */ }
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("secure_terminal_lock_dialog")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Secured Terminal",
                    tint = alertColor,
                    modifier = Modifier.size(56.dp)
                )
                
                Text(
                    "KomaRasa Secure Terminal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    "Terminal ini sedang dikunci untuk keamanan. Masukkan PIN '${viewModel.currentUser?.username?.uppercase() ?: "Cashier"}' untuk membuka kembali.",
                    fontSize = 17.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..6) {
                        val active = localEnteredPin.length >= i
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    color = if (active) Color.Black else Color.LightGray,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                if (showLocalError) {
                    Text(
                        "PIN Salah! Silakan coba lagi.",
                        color = Color.Red,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TactileNumpad(
                    enteredPin = localEnteredPin,
                    onPinChange = {
                        localEnteredPin = it
                        showLocalError = false
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val success = viewModel.unlockTerminal(localEnteredPin)
                            if (success) {
                                localEnteredPin = ""
                                showLocalError = false
                            } else {
                                showLocalError = true
                                localEnteredPin = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = successColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Unlock", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
