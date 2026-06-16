package id.komarasa.pos.features.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.User

@Composable
fun UpdatePinDialog(
    user: User,
    primaryColor: Color,
    onDismiss: () -> Unit,
    onUpdatePin: (String) -> Unit
) {
    var newPinInput by remember { mutableStateOf("") }
    var pinEditErrorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Security PIN: ${user.username.uppercase()}", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan PIN numerik baru (maksimal 8 angka) untuk mengamankan akun ini.", fontSize = 13.sp, color = Color.Gray)
                OutlinedTextField(
                    value = newPinInput,
                    onValueChange = { 
                        if (it.length <= 8 && it.all { char -> char.isDigit() }) {
                            newPinInput = it
                        }
                    },
                    label = { Text("PIN Baru (Numerik)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("update_pin_input")
                )
                if (pinEditErrorMsg != null) {
                    Text(pinEditErrorMsg!!, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPinInput.length < 6) {
                        pinEditErrorMsg = "PIN must be at least 6 digits."
                        return@Button
                    }
                    if (!newPinInput.all { it.isDigit() }) {
                        pinEditErrorMsg = "PIN must be numeric only."
                        return@Button
                    }
                    onUpdatePin(newPinInput)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier.testTag("update_pin_confirm_btn")
            ) {
                Text("Update PIN", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color.Gray)
            }
        }
    )
}
