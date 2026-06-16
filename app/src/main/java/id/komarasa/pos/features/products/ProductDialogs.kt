package id.komarasa.pos.features.products

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.data.model.Product

@Composable
fun AddProductDialog(
    viewModel: ProductViewModel,
    onDismiss: () -> Unit,
    userRole: String,
    username: String,
    primaryColor: Color,
    lightSandColor: Color
) {
    val categoriesList by viewModel.categoriesFlow.collectAsStateWithLifecycle()
    val categories = categoriesList.map { it.name }.ifEmpty { listOf("Food", "Beverage", "Snack") }

    var name by remember { mutableStateOf("") }
    var category by remember(categories) { mutableStateOf(if (categories.isNotEmpty()) categories.first() else "Food") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var minThreshold by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Standard F&B Product", fontWeight = FontWeight.Bold, color = Color.Black) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text("Product Name") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("add_prod_name")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Category Selector", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    categories.forEach { cat ->
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .background(if (category == cat) primaryColor else lightSandColor, RoundedCornerShape(6.dp))
                                .border(1.dp, if (category == cat) primaryColor else Color.LightGray, RoundedCornerShape(6.dp))
                                .clickable { category = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(cat, color = if (category == cat) Color.White else Color.Black, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = price, onValueChange = { price = it }, label = { Text("Price (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("add_prod_price")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = stock, onValueChange = { stock = it }, label = { Text("Initial Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("add_prod_stock")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = minThreshold, onValueChange = { minThreshold = it }, label = { Text("Low Stock Alert Threshold") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val prcLong = price.toLongOrNull() ?: 0L
                    val stkInt = stock.toIntOrNull() ?: 0
                    val thresInt = minThreshold.toIntOrNull() ?: 5
                    if (name.isNotBlank() && prcLong > 0) {
                        viewModel.addProduct(name, category, prcLong, stkInt, thresInt, userRole, username)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                modifier = Modifier.testTag("add_prod_save_btn")
            ) { Text("Add Item", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EditProductDialog(
    prod: Product,
    viewModel: ProductViewModel,
    onDismiss: () -> Unit,
    userRole: String,
    username: String,
    primaryColor: Color,
    lightSandColor: Color
) {
    val categoriesList by viewModel.categoriesFlow.collectAsStateWithLifecycle()
    val categories = categoriesList.map { it.name }.ifEmpty { listOf("Food", "Beverage", "Snack") }

    var name by remember { mutableStateOf(prod.name) }
    var category by remember { mutableStateOf(prod.category) }
    var price by remember { mutableStateOf(prod.price.toString()) }
    var stock by remember { mutableStateOf(prod.stock.toString()) }
    var minThreshold by remember { mutableStateOf(prod.lowStockThreshold.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modify ${prod.name}", fontWeight = FontWeight.Bold, color = Color.Black) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text("Product Name") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("edit_prod_name")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Category Selector", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    categories.forEach { cat ->
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .background(if (category == cat) primaryColor else lightSandColor, RoundedCornerShape(6.dp))
                                .border(1.dp, if (category == cat) primaryColor else Color.LightGray, RoundedCornerShape(6.dp))
                                .clickable { category = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(cat, color = if (category == cat) Color.White else Color.Black, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = price, onValueChange = { price = it }, label = { Text("Price (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("edit_prod_price")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = stock, onValueChange = { stock = it }, label = { Text("Active Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth().testTag("edit_prod_stock")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = minThreshold, onValueChange = { minThreshold = it }, label = { Text("Low Stock Alert Threshold") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor, unfocusedBorderColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val prcLong = price.toLongOrNull() ?: prod.price
                    val stkInt = stock.toIntOrNull() ?: prod.stock
                    val thresInt = minThreshold.toIntOrNull() ?: prod.lowStockThreshold
                    if (name.isNotBlank()) {
                        viewModel.editProduct(prod.id, name, category, prcLong, stkInt, thresInt, userRole, username)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.White),
                modifier = Modifier.testTag("edit_prod_save_btn")
            ) { Text("Apply Changes", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
