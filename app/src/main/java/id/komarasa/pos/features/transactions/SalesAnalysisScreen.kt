package id.komarasa.pos.features.transactions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.util.CurrencyFormatter

@Composable
fun SalesAnalysisScreen(
    transactions: List<TransactionEntity>,
    products: List<Product>,
    primaryColor: Color,
    successColor: Color
) {
    val totalRevenue = transactions.sumOf { it.total }
    val averageTxn = if (transactions.isNotEmpty()) totalRevenue / transactions.size else 0L
    val lowStockCount = products.count { it.stock <= it.lowStockThreshold }
    val darkCoffeeColor = Color(0xFF111827)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Sales Report & Analysis", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                Text("Real-time revenue metrics and product indicators", fontSize = 13.sp, color = Color.Gray)
            }
        }

        // Summary metric cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F8F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("TOTAL REVENUE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = successColor)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(CurrencyFormatter.formatRupiah(totalRevenue), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = successColor)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEB))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("LOW STOCK ALERTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$lowStockCount Item(s)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FB))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("TRANSACTIONS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2980B9))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${transactions.size} Sales", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2980B9))
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("AVG BILL BASKET", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB7950B))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(CurrencyFormatter.formatRupiah(averageTxn), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB7950B))
                    }
                }
            }
        }

        // Low stock items listing widget
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("ACTIVE LOW-STOCK BULLETINS", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    val lowStocks = products.filter { it.stock <= it.lowStockThreshold }
                    if (lowStocks.isEmpty()) {
                        Text("No stock items are currently running critically low.", color = successColor, fontSize = 13.sp)
                    } else {
                        lowStocks.forEach { prod ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prod.name, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${prod.stock} units left", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Warning, contentDescription = "Alert", tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // F&B Method Breakdown
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("BREAKDOWN BY PAYMENT OPTIONS", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(8.dp))

                    val methods = listOf("CASH", "QRIS")
                    methods.forEach { met ->
                        val sublist = transactions.filter { it.paymentMethod == met }
                        val amt = sublist.sumOf { it.total }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(met, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                            Text("${CurrencyFormatter.formatRupiah(amt)} (${sublist.size} sells)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
