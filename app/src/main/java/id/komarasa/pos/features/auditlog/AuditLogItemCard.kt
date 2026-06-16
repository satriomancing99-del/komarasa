package id.komarasa.pos.features.auditlog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.AuditLog
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun AuditLogItemCard(
    log: AuditLog,
    primaryColor: Color,
    dateFormat: SimpleDateFormat
) {
    var isExpanded by remember { mutableStateOf(false) }

    val badgeColor = when (log.eventType) {
        "LOGIN_SUCCESS", "DATABASE_BACKUP", "DATABASE_RESTORE" -> Color(0xFF10B981)
        "LOGIN_FAILED", "DELETE_PRODUCT" -> Color(0xFFEF4444)
        "PRICE_CHANGE", "STOCK_CHANGE", "PIN_CHANGE" -> Color(0xFFF59E0B)
        "CHECKOUT" -> Color(0xFF3B82F6)
        "LOGOUT" -> Color(0xFF6B7280)
        else -> primaryColor
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_log_item_${log.id}")
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(badgeColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = log.eventType,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = dateFormat.format(Date(log.timestamp)),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = log.description,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Black
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val userDisplay = if (log.username != null) {
                    "User: ${log.username} (${log.role ?: "N/A"}) [ID: ${log.userId ?: -1}]"
                } else {
                    "User: System / Guest"
                }
                Text(
                    text = userDisplay,
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Text(
                    text = "Log ID: #${log.id}",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }

            val hasData = !log.dataBefore.isNullOrEmpty() || !log.dataAfter.isNullOrEmpty()
            if (hasData) {
                HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.testTag("expand_log_data_btn_${log.id}")
                    ) {
                        Text(
                            text = if (isExpanded) "Hide Data Details" else "Show Data Details",
                            fontSize = 12.sp,
                            color = primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9FAFB), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        log.dataBefore?.let { before ->
                            Text(
                                text = "Sebelum (Before):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = before,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.testTag("log_data_before_${log.id}")
                            )
                        }

                        if (log.dataBefore != null && log.dataAfter != null) {
                            HorizontalDivider(color = Color(0xFFE5E7EB))
                        }

                        log.dataAfter?.let { after ->
                            Text(
                                text = "Sesudah (After):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = after,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.testTag("log_data_after_${log.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
