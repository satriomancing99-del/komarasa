package id.komarasa.pos.data.model

data class CartItem(
    val product: Product,
    val quantity: Int,
    val note: String = ""
) {
    val subtotal: Long
        get() = product.price * quantity
}
