package id.komarasa.pos.features.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RoleWarningWidget(roleNeeded: String, currentRole: String, onSwitchUserClick: () -> Unit) {
    val darkCoffeeColor = Color(0xFF111827)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Lock,
            contentDescription = "Permission Blocked",
            tint = Color(0xFFE74C3C),
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "ACCESS RESTRICTED",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = darkCoffeeColor
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Your current staff credential authority is role '$currentRole', but view permissions require '$roleNeeded' authority.",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 19.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onSwitchUserClick,
            colors = ButtonDefaults.buttonColors(containerColor = darkCoffeeColor)
        ) {
            Text("Switch Worker Account", color = Color.White)
        }
    }
}
