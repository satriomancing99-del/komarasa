package id.komarasa.pos.features.auditlog

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AuditLogScreen(
    viewModel: AuditLogViewModel,
    primaryColor: Color,
    lightSandColor: Color
) {
    val context = LocalContext.current
    val auditLogs by viewModel.filteredAuditLogs.collectAsStateWithLifecycle()
    val activeFilterEventType by viewModel.filterEventType.collectAsStateWithLifecycle()
    val filterStartDate by viewModel.filterStartDate.collectAsStateWithLifecycle()
    val filterEndDate by viewModel.filterEndDate.collectAsStateWithLifecycle()

    var showEventFilterDropdown by remember { mutableStateOf(false) }

    val eventTypes = listOf(
        "ALL", "LOGIN_SUCCESS", "LOGIN_FAILED", "LOGOUT", "ADD_PRODUCT",
        "EDIT_PRODUCT", "DELETE_PRODUCT", "PRICE_CHANGE", "STOCK_CHANGE",
        "CHECKOUT", "REPRINT_RECEIPT", "STORE_SETTINGS_CHANGE", "PIN_CHANGE",
        "DATABASE_BACKUP", "DATABASE_RESTORE"
    )

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AUDIT LOG SYSTEM", fontWeight = FontWeight.Black, fontSize = 24.sp, color = primaryColor, letterSpacing = 1.sp)

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Filter Logs", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.3f)) {
                        OutlinedButton(
                            onClick = { showEventFilterDropdown = true },
                            modifier = Modifier.fillMaxWidth().testTag("filter_event_dropdown_btn")
                        ) {
                            Text(text = "Event: $activeFilterEventType", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                        DropdownMenu(expanded = showEventFilterDropdown, onDismissRequest = { showEventFilterDropdown = false }) {
                            eventTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        viewModel.setFilterEventType(type)
                                        showEventFilterDropdown = false
                                    },
                                    modifier = Modifier.testTag("filter_event_item_$type")
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val calendar = Calendar.getInstance()
                            filterStartDate?.let { calendar.timeInMillis = it }
                            DatePickerDialog(context, { _, year, month, dayOfMonth ->
                                val startCal = Calendar.getInstance().apply {
                                    set(year, month, dayOfMonth, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                viewModel.setFilterDateRange(startCal.timeInMillis, filterEndDate)
                            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier.weight(1f).testTag("filter_start_date_btn")
                    ) {
                        val text = filterStartDate?.let { displayDateFormat.format(Date(it)) } ?: "Start Date"
                        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            val calendar = Calendar.getInstance()
                            filterEndDate?.let { calendar.timeInMillis = it }
                            DatePickerDialog(context, { _, year, month, dayOfMonth ->
                                val endCal = Calendar.getInstance().apply {
                                    set(year, month, dayOfMonth, 23, 59, 59)
                                    set(Calendar.MILLISECOND, 999)
                                }
                                viewModel.setFilterDateRange(filterStartDate, endCal.timeInMillis)
                            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier.weight(1f).testTag("filter_end_date_btn")
                    ) {
                        val text = filterEndDate?.let { displayDateFormat.format(Date(it)) } ?: "End Date"
                        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    IconButton(
                        onClick = { viewModel.resetFilters() },
                        modifier = Modifier.background(lightSandColor, CircleShape).testTag("filter_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Filters", tint = primaryColor)
                    }
                }
            }
        }

        if (auditLogs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No audit logs found matching filters.", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("audit_logs_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(auditLogs, key = { it.id }) { log ->
                    AuditLogItemCard(log = log, primaryColor = primaryColor, dateFormat = dateFormat)
                }
            }
        }
    }
}
