package id.komarasa.pos.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.User

@Composable
fun UserManagementScreen(
    viewModel: AuthViewModel,
    users: List<User>,
    primaryColor: Color,
    onLoginUserSelect: (User) -> Unit
) {
    val currentRole = viewModel.currentUser?.role ?: "GUEST"
    val isAdmin = currentRole == "ADMIN"
    val darkCoffeeColor = Color(0xFF111827)

    var pinEditUser by remember { mutableStateOf<User?>(null) }
    var showAddStaffDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Person,
            contentDescription = "Staff",
            tint = primaryColor,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(10.dp))
        Text("Staff & Worker Check-In", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = darkCoffeeColor)
        Text("Select worker identity below to change role dashboard view", fontSize = 13.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)

        Spacer(modifier = Modifier.height(24.dp))

        if (isAdmin) {
            Button(
                onClick = { showAddStaffDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .widthIn(max = 480.dp)
                    .padding(bottom = 12.dp)
                    .testTag("add_staff_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Staff")
                Spacer(modifier = Modifier.width(8.dp))
                Text("ADD STAFF ACCOUNT", fontWeight = FontWeight.Bold)
            }
        }

        if (users.isEmpty()) {
            Text("Initializing system users...", color = Color.LightGray)
        } else {
            users.forEach { usr ->
                val isActive = viewModel.currentUser?.id == usr.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .widthIn(max = 480.dp)
                        .padding(vertical = 6.dp)
                        .clickable { onLoginUserSelect(usr) }
                        .testTag("user_pill_${usr.username}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Color(0xFFEFEBE9) else Color.White
                    ),
                    border = if (isActive) BorderStroke(1.dp, primaryColor) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = usr.username.uppercase(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Black
                            )
                            Text(
                                text = if (usr.role == "ADMIN") "Full access to settings, sales reports & products" else "Standard cashier permissions for POS & transactions",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val canEditPin = isAdmin || viewModel.currentUser?.id == usr.id
                            if (canEditPin) {
                                IconButton(
                                    onClick = { pinEditUser = usr },
                                    modifier = Modifier.testTag("change_pin_${usr.username}_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Ubah PIN",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Select User",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        if (viewModel.currentUser != null) {
            OutlinedButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.testTag("sign_out_btn")
            ) {
                Text("Log Out / Close Safe", color = Color.Red)
            }
        }
    }

    if (showAddStaffDialog) {
        RegisterStaffDialog(
            primaryColor = primaryColor,
            onDismiss = { showAddStaffDialog = false },
            onRegister = { username, role, pin, callback ->
                viewModel.registerUser(username, role, pin, callback)
            }
        )
    }

    if (pinEditUser != null) {
        val userToEdit = pinEditUser!!
        UpdatePinDialog(
            user = userToEdit,
            primaryColor = primaryColor,
            onDismiss = { pinEditUser = null },
            onUpdatePin = { newPin ->
                viewModel.updateUserPin(userToEdit.id, newPin)
            }
        )
    }
}
