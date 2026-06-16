package id.komarasa.pos.features.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterStaffDialog(
    primaryColor: Color,
    onDismiss: () -> Unit,
    onRegister: (String, String, String, (Boolean, String?) -> Unit) -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }
    var roleInput by remember { mutableStateOf("CASHIER") }
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register New Staff Account", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Register a new administrator or cashier to the local POS system.", fontSize = 13.sp, color = Color.Gray)
                
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Username") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_staff_username")
                )

                Text("Role:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Black)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { roleInput = "CASHIER" }
                    ) {
                        RadioButton(
                            selected = roleInput == "CASHIER",
                            onClick = { roleInput = "CASHIER" },
                            colors = RadioButtonDefaults.colors(selectedColor = primaryColor)
                        )
                        Text("CASHIER", color = Color.Black)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { roleInput = "ADMIN" }
                    ) {
                        RadioButton(
                            selected = roleInput == "ADMIN",
                            onClick = { roleInput = "ADMIN" },
                            colors = RadioButtonDefaults.colors(selectedColor = primaryColor)
                        )
                        Text("ADMIN", color = Color.Black)
                    }
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { 
                        if (it.length <= 8 && it.all { char -> char.isDigit() }) {
                            pinInput = it
                        }
                    },
                    label = { Text("PIN (Min 6 Digits, Numeric)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_staff_pin")
                )

                OutlinedTextField(
                    value = confirmPinInput,
                    onValueChange = { 
                        if (it.length <= 8 && it.all { char -> char.isDigit() }) {
                            confirmPinInput = it
                        }
                    },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_staff_confirm_pin")
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (usernameInput.isBlank()) {
                        errorMsg = "Username cannot be empty."
                        return@Button
                    }
                    if (pinInput.length < 6) {
                        errorMsg = "PIN must be at least 6 digits."
                        return@Button
                    }
                    if (pinInput != confirmPinInput) {
                        errorMsg = "PINs do not match."
                        return@Button
                    }
                    errorMsg = null
                    onRegister(usernameInput, roleInput, pinInput) { success, err ->
                        if (success) {
                            onDismiss()
                        } else {
                            errorMsg = err ?: "Failed to register user."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier.testTag("add_staff_confirm_btn")
            ) {
                Text("Register Staff", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color.Gray)
            }
        }
    )
}
