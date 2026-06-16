package id.komarasa.pos.features.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.model.User
import id.komarasa.pos.util.CurrencyFormatter
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

private fun parseItemsJson(jsonStr: String): List<Triple<String, Int, Long>> {
    val list = mutableListOf<Triple<String, Int, Long>>()
    try {
        val itemsArr = JSONArray(jsonStr)
        for (i in 0 until itemsArr.length()) {
            val obj = itemsArr.getJSONObject(i)
            list.add(Triple(obj.optString("name", "Item"), obj.optInt("quantity", 0), obj.optLong("price", 0L)))
        }
    } catch (e: Exception) {}
    return list
}

@Composable
fun TransactionHistoryScreen(
    viewModel: TransactionViewModel,
    transactions: List<TransactionEntity>,
    currentUser: User?,
    primaryColor: Color,
    successColor: Color,
    alertColor: Color
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val isAdmin = currentUser?.role == "ADMIN"
    val darkCoffeeColor = MaterialTheme.colorScheme.onBackground
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Transaction History", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = darkCoffeeColor)
        Text("Search previously printed local records & reprint receipts", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(10.dp))

        if (isAdmin) {
            Button(
                onClick = { viewModel.exportSalesHistoryToPdf(context, currentUser.role, currentUser.username) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("export_pdf_button"),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Export Laporan PDF", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Laporan PDF (30 Hari Terakhir)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it },
            placeholder = { Text("Search by Cashier, ID, Method...", fontSize = 13.sp) },
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        val filteredTxns = transactions.filter {
            it.id.contains(searchQuery, ignoreCase = true) ||
            it.cashierName.contains(searchQuery, ignoreCase = true) ||
            it.paymentMethod.contains(searchQuery, ignoreCase = true)
        }

        if (filteredTxns.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No transactions found, or database is vacant.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredTxns) { txn ->
                    var isExpanded by remember { mutableStateOf(false) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(txn.id, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = darkCoffeeColor)
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand", tint = Color.Gray, modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text("Cashier: ${txn.cashierName.uppercase()}", fontSize = 11.sp, color = Color.Gray)
                                    Text("Payment: ${txn.paymentMethod}", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = SimpleDateFormat("dd MMM YYYY, HH:mm", Locale.getDefault()).format(Date(txn.timestamp)),
                                        fontSize = 11.sp, color = Color.LightGray
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(CurrencyFormatter.formatRupiah(txn.total), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = primaryColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { viewModel.prepareReprintReceiptText(txn, currentUser?.role ?: "", currentUser?.username ?: "") },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(26.dp).testTag("reprint_btn_${txn.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFEBE9)),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = "Reprint", modifier = Modifier.size(10.dp), tint = primaryColor)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reprint Receipt", fontSize = 11.sp, color = primaryColor, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Item Details:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = darkCoffeeColor)
                                    val parsedItems = remember(txn.itemsJson) { parseItemsJson(txn.itemsJson) }
                                    if (parsedItems.isEmpty() && txn.itemsJson.isNotEmpty() && txn.itemsJson != "[]") {
                                        Text("Error parsing items", fontSize = 11.sp, color = alertColor)
                                    }
                                    parsedItems.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${item.first} x${item.second}", fontSize = 11.sp, color = Color.DarkGray)
                                            Text(CurrencyFormatter.formatRupiah(item.third * item.second), fontSize = 11.sp, color = Color.DarkGray)
                                        }
                                    }
                                    if (txn.discount > 0) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Discount", fontSize = 11.sp, color = alertColor)
                                            Text("-${CurrencyFormatter.formatRupiah(txn.discount)}", fontSize = 11.sp, color = alertColor)
                                        }
                                    }
                                    if (txn.tax > 0) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Tax", fontSize = 11.sp, color = Color.Gray)
                                            Text(CurrencyFormatter.formatRupiah(txn.tax), fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
