package id.komarasa.pos.features.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import id.komarasa.pos.data.model.User
import kotlinx.coroutines.launch

@Composable
fun LoginPinDialog(
    user: User,
    viewModel: AuthViewModel,
    onDismiss: () -> Unit,
    primaryColor: Color
) {
    var enteredPin by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Authenticate: ${user.username.uppercase()}", 
                fontWeight = FontWeight.Bold, 
                fontSize = 22.sp,
                color = Color.Black
            ) 
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Enter the PIN code to log in as ${user.role}. (Default: 123)",
                    fontSize = 17.sp,
                    color = Color.DarkGray
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    for (i in 1..6) {
                        val active = enteredPin.length >= i
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = if (active) primaryColor else Color(0xFFE5E7EB),
                                    shape = CircleShape
                                )
                                .border(1.dp, if (active) primaryColor else Color.LightGray, CircleShape)
                        )
                    }
                }

                OutlinedTextField(
                    value = enteredPin,
                    onValueChange = { if (it.length <= 8) enteredPin = it },
                    placeholder = { Text("Enter PIN...") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    singleLine = true,
                    readOnly = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth(0.9f).height(56.dp).testTag("login_pin_input")
                )

                viewModel.loginErrorMsg?.let { error ->
                    Text(error, color = Color.Red, fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 2.dp))
                }

                TactileNumpad(
                    enteredPin = enteredPin,
                    onPinChange = { enteredPin = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    coroutineScope.launch {
                        val auth = viewModel.selectUserRole(user.username, enteredPin)
                        if (auth) {
                            onDismiss()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(0.9f).height(40.dp).testTag("login_confirm_btn")
            ) {
                Text("AUTHORIZE LOGIN", fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 17.sp)
            }
        }
    )
}
