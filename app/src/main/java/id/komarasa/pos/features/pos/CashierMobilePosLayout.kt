package id.komarasa.pos.features.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.features.products.ProductViewModel
import id.komarasa.pos.util.CurrencyFormatter

@Composable
fun CashierMobilePosLayout(
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    productViewModel: ProductViewModel,
    products: List<Product>,
    categoriesList: List<id.komarasa.pos.data.model.CategoryEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    cashierName: String,
    cartItemCount: Int,
    finalTotal: Long,
    taxRate: Double,
    primaryColor: Color,
    successColor: Color
) {
    var currentMobileTab by remember { mutableStateOf("MENU") } // "MENU" or "BASKET"

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val labelTabs = listOf("MENU" to "Browse Menu", "BASKET" to "Basket & Checkout ($cartItemCount)")
            labelTabs.forEach { (route, label) ->
                val isSel = currentMobileTab == route
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSel) MaterialTheme.colorScheme.surface else Color.Transparent, RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { currentMobileTab = route }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        if (currentMobileTab == "MENU") {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                ProductSelectionGrid(
                    products = products,
                    categoriesList = categoriesList,
                    selectedCategory = productViewModel.selectedCategory,
                    onSelectCategory = { productViewModel.selectedCategory = it },
                    onAddToCart = { cartViewModel.addToCart(it) },
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    primaryColor = primaryColor,
                    testTagSuffix = "_mob"
                )
            }

            if (cartItemCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable { currentMobileTab = "BASKET" },
                    shadowElevation = 8.dp,
                    color = primaryColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Basket ($cartItemCount items)", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(CurrencyFormatter.formatRupiah(finalTotal), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CartSummaryPanel(
                    cartItems = cartViewModel.activeCart,
                    onAddToCart = { cartViewModel.addToCart(it) },
                    onReduceQuantity = { cartViewModel.reduceQuantityInCart(it) },
                    discountInput = checkoutViewModel.discountInput,
                    onDiscountInputChange = { checkoutViewModel.discountInput = it },
                    taxRate = taxRate,
                    selectedPaymentMethod = checkoutViewModel.selectedPaymentMethod,
                    onSelectPaymentMethod = { checkoutViewModel.selectedPaymentMethod = it },
                    cashReceivedInput = checkoutViewModel.cashReceivedInput,
                    onCashReceivedInputChange = { checkoutViewModel.cashReceivedInput = it },
                    onCheckoutClick = {
                        checkoutViewModel.processCheckout(cartViewModel.activeCart, cashierName) {
                            cartViewModel.clearCart()
                        }
                    },
                    primaryColor = primaryColor,
                    successColor = successColor,
                    testTagSuffix = "_mob"
                )
            }
        }
    }
}
