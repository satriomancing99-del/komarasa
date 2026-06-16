package id.komarasa.pos.features.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.features.products.ProductViewModel

@Composable
fun CashierPosScreen(
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    productViewModel: ProductViewModel,
    cashierName: String,
    primaryColor: Color,
    successColor: Color,
    lightSandColor: Color
) {
    var searchQuery by remember { mutableStateOf("") }
    
    val products by productViewModel.productsFlow.collectAsStateWithLifecycle()
    val categoriesList by productViewModel.categoriesFlow.collectAsStateWithLifecycle()
    val settings by checkoutViewModel.settingsFlow.collectAsStateWithLifecycle()

    val cartItemCount = cartViewModel.activeCart.sumOf { it.quantity }
    val subtotal = cartViewModel.activeCart.sumOf { it.subtotal }
    val flatDiscount = (checkoutViewModel.discountInput.toDoubleOrNull() ?: 0.0).toLong()
    val tax = Math.round((subtotal - flatDiscount) * (settings.taxRate / 100.0))
    val finalTotal = (subtotal - flatDiscount) + tax

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProductSelectionGrid(
                        products = products,
                        categoriesList = categoriesList,
                        selectedCategory = productViewModel.selectedCategory,
                        onSelectCategory = { productViewModel.selectedCategory = it },
                        onAddToCart = { cartViewModel.addToCart(it) },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        primaryColor = primaryColor
                    )
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(topStart = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    CartSummaryPanel(
                        cartItems = cartViewModel.activeCart,
                        onAddToCart = { cartViewModel.addToCart(it) },
                        onReduceQuantity = { cartViewModel.reduceQuantityInCart(it) },
                        discountInput = checkoutViewModel.discountInput,
                        onDiscountInputChange = { checkoutViewModel.discountInput = it },
                        taxRate = settings.taxRate,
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
                        successColor = successColor
                    )
                }
            }
        } else {
            CashierMobilePosLayout(
                cartViewModel = cartViewModel,
                checkoutViewModel = checkoutViewModel,
                productViewModel = productViewModel,
                products = products,
                categoriesList = categoriesList,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                cashierName = cashierName,
                cartItemCount = cartItemCount,
                finalTotal = finalTotal,
                taxRate = settings.taxRate,
                primaryColor = primaryColor,
                successColor = successColor
            )
        }
    }
}
