package id.komarasa.pos.features.pos

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import id.komarasa.pos.data.model.CartItem
import id.komarasa.pos.data.model.Product

class CartViewModel(application: Application) : AndroidViewModel(application) {

    var activeCart by mutableStateOf<List<CartItem>>(emptyList())
        private set

    fun addToCart(product: Product) {
        val existingIndex = activeCart.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val element = activeCart[existingIndex]
            if (element.quantity + 1 > product.stock) {
                return
            }
            val updated = activeCart.toMutableList()
            updated[existingIndex] = element.copy(quantity = element.quantity + 1)
            activeCart = updated
        } else {
            if (product.stock < 1) return
            activeCart = activeCart + CartItem(product = product, quantity = 1)
        }
    }

    fun reduceQuantityInCart(product: Product) {
        val existingIndex = activeCart.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val element = activeCart[existingIndex]
            val updated = activeCart.toMutableList()
            if (element.quantity > 1) {
                updated[existingIndex] = element.copy(quantity = element.quantity - 1)
            } else {
                updated.removeAt(existingIndex)
            }
            activeCart = updated
        }
    }

    fun removeFromCart(product: Product) {
        activeCart = activeCart.filter { it.product.id != product.id }
    }

    fun clearCart() {
        activeCart = emptyList()
    }
}
