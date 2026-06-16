package id.komarasa.pos.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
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
import id.komarasa.pos.features.shared.KomaRasaLogo
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    users: List<User>,
    primaryColor: Color
) {
    var selectedUser by remember { mutableStateOf<User?>(null) }
    var enteredPin by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F5)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("login_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KomaRasaLogo(tintColor = primaryColor, scale = 0.9f)

                Text("Employee Login", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryColor)
                Text(
                    text = "Select your profile and enter your security PIN code to check in.",
                    fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text("Select Profile:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    users.forEach { user ->
                        val isSelected = selectedUser?.id == user.id
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedUser = user
                                    enteredPin = ""
                                }
                                .testTag("login_profile_${user.username}"),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFFEFEBE9) else Color(0xFFF5F5F5)
                            ),
                            border = if (isSelected) BorderStroke(2.dp, primaryColor) else BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = if (user.role == "ADMIN") Icons.Default.Shield else Icons.Default.Person,
                                        contentDescription = user.role,
                                        tint = if (isSelected) primaryColor else Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = user.username.uppercase(),
                                        fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black
                                    )
                                    Text(text = user.role, fontSize = 9.sp, color = Color.DarkGray)
                                }
                            }
                        }
                    }
                }

                if (selectedUser != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Entering PIN for: ${selectedUser!!.username.uppercase()}",
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Black
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        for (i in 1..6) {
                            val active = enteredPin.length >= i
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        color = if (active) primaryColor else Color(0xFFE5E7EB),
                                        shape = CircleShape
                                    )
                                    .border(1.dp, if (active) primaryColor else Color.LightGray, CircleShape)
                            )
                        }
                    }

                    viewModel.loginErrorMsg?.let { error ->
                        Text(
                            error, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }

                    TactileNumpad(
                        enteredPin = enteredPin,
                        onPinChange = { enteredPin = it }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                viewModel.selectUserRole(selectedUser!!.username, enteredPin)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("login_submit_btn")
                    ) {
                        Text("LOGIN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
