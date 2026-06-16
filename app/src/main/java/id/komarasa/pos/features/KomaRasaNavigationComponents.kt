package id.komarasa.pos.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.shared.KomaRasaLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KomaRasaTopBar(
    authViewModel: AuthViewModel,
    activeRoute: String,
    onRouteChanged: (String) -> Unit,
    primaryColor: Color,
    darkCoffeeColor: Color,
    lightSandColor: Color,
    currentRole: String
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KomaRasaLogo(tintColor = primaryColor, scale = 1.0f)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "POS LIVE", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Gray,
                    modifier = Modifier.background(lightSandColor, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        },
        actions = {
            IconButton(onClick = { authViewModel.lockTerminal() }, modifier = Modifier.testTag("terminal_manual_lock_btn")) {
                Icon(Icons.Default.Lock, contentDescription = "Lock Terminal", tint = Color.Gray)
            }
            TextButton(onClick = { onRouteChanged("USERS") }) {
                Icon(Icons.Default.Person, contentDescription = "User info", tint = darkCoffeeColor)
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(authViewModel.currentUser?.username?.uppercase() ?: "NO ACTIVE WORKER", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = darkCoffeeColor)
                    Text("Role: $currentRole", fontSize = 9.sp, color = Color.Gray)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAF8F5))
    )
}

@Composable
fun KomaRasaBottomBar(
    activeRoute: String,
    onRouteChanged: (String) -> Unit,
    isAdmin: Boolean,
    primaryColor: Color,
    lightSandColor: Color
) {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        val items = listOf(
            Triple("CASHIER", Icons.Default.ShoppingCart, "Cashier"),
            Triple("PRODUCTS", Icons.AutoMirrored.Filled.List, "Products"),
            Triple("HISTORY", Icons.Default.History, "Sales Log"),
            Triple("REPORTS", Icons.Default.BarChart, "Analysis"),
            Triple("SETTINGS", Icons.Default.Settings, "Settings")
        )
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = activeRoute == route, onClick = { onRouteChanged(route) }, icon = { Icon(icon, contentDescription = label) }, label = { Text(label, fontSize = 9.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = primaryColor, selectedTextColor = primaryColor, indicatorColor = lightSandColor)
            )
        }
        if (isAdmin) {
            NavigationBarItem(
                selected = activeRoute == "AUDIT", onClick = { onRouteChanged("AUDIT") }, icon = { Icon(Icons.Default.Assignment, contentDescription = "Audit Log") }, label = { Text("Audit Log", fontSize = 9.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = primaryColor, selectedTextColor = primaryColor, indicatorColor = lightSandColor),
                modifier = Modifier.testTag("nav_audit_log_btn")
            )
        }
    }
}
