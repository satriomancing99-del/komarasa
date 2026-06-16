package id.komarasa.pos.features.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.CartItem
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.features.shared.BasicTextFieldNoFrame
import id.komarasa.pos.util.CurrencyFormatter

@Composable
fun CartSummaryPanel(
    cartItems: List<CartItem>,
    onAddToCart: (Product) -> Unit,
    onReduceQuantity: (Product) -> Unit,
    discountInput: String,
    onDiscountInputChange: (String) -> Unit,
    taxRate: Double,
    selectedPaymentMethod: String,
    onSelectPaymentMethod: (String) -> Unit,
    cashReceivedInput: String,
    onCashReceivedInputChange: (String) -> Unit,
    onCheckoutClick: () -> Unit,
    primaryColor: Color,
    successColor: Color,
    testTagSuffix: String = ""
) {
    val subtotal = cartItems.sumOf { it.subtotal }
    val flatDiscount = (discountInput.toDoubleOrNull() ?: 0.0).toLong()
    val tax = Math.round((subtotal - flatDiscount) * (taxRate / 100.0))
    val finalTotal = (subtotal - flatDiscount) + tax

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("CASHIER BASKET", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 15.sp, letterSpacing = 0.5.sp)

        Box(modifier = Modifier.weight(1f)) {
            if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Empty", tint = Color.LightGray, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Basket is empty. Select products to sell.", textAlign = TextAlign.Center, color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(cartItems) { cartItem ->
                        CartItemRow(
                            cartItem = cartItem,
                            onAddToCart = onAddToCart,
                            onReduceQuantity = onReduceQuantity,
                            primaryColor = primaryColor,
                            testTagSuffix = testTagSuffix
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                Text(CurrencyFormatter.formatRupiah(subtotal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Discount (Rp)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                BasicTextFieldNoFrame(
                    value = discountInput,
                    onValueChange = onDiscountInputChange,
                    placeholder = "0"
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tax (${taxRate}%)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                Text(CurrencyFormatter.formatRupiah(tax), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 2.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("GRAND TOTAL", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(CurrencyFormatter.formatRupiah(finalTotal), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text("Payment Method", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val paymentMethods = listOf(
                "CASH" to Icons.Default.Payments, 
                "QRIS" to Icons.Default.QrCode
            )
            paymentMethods.forEach { (method, icon) ->
                val isSel = selectedPaymentMethod == method
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSel) primaryColor else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                        .clickable { onSelectPaymentMethod(method) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon, 
                            contentDescription = method, 
                            tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, 
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = method,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (selectedPaymentMethod == "CASH") {
            OutlinedTextField(
                value = cashReceivedInput,
                onValueChange = onCashReceivedInputChange,
                placeholder = { Text("Cash Amount Received (Rp)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_received_input$testTagSuffix")
            )
            
            val changeAmount = (cashReceivedInput.toLongOrNull() ?: finalTotal) - finalTotal
            if (changeAmount >= 0) {
                Text("Change Return: ${CurrencyFormatter.formatRupiah(changeAmount)}", color = successColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("Underpaid Deficit: ${CurrencyFormatter.formatRupiah(-changeAmount)}", color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = onCheckoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = successColor, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .testTag("checkout_btn$testTagSuffix"),
            enabled = cartItems.isNotEmpty(),
            shape = RoundedCornerShape(6.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = "Checkout", modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Checkout & Print", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
