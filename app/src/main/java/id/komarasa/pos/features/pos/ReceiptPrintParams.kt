package id.komarasa.pos.features.pos

import id.komarasa.pos.printer.PrintItem

data class ReceiptPrintParams(
    val storeName: String,
    val address: String,
    val phone: String,
    val header: String,
    val footer: String,
    val cashier: String,
    val paymentMethod: String,
    val items: List<PrintItem>,
    val subtotal: Long,
    val discount: Long,
    val tax: Long,
    val total: Long,
    val received: Long,
    val change: Long
)
