package id.komarasa.pos.printer

data class PrintItem(
    val name: String,
    val quantity: Int,
    val price: Long,
    val subtotal: Long
)
