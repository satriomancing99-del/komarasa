package id.komarasa.pos.printer

import id.komarasa.pos.util.CurrencyFormatter

object ReceiptFormatter {

    fun createReceiptPreviewText(
        storeName: String,
        address: String,
        phone: String,
        header: String,
        footer: String,
        cashier: String,
        paymentMethod: String,
        items: List<PrintItem>,
        subtotal: Long,
        discount: Long,
        tax: Long,
        total: Long,
        received: Long,
        change: Long
    ): String {
        val sb = java.lang.StringBuilder()
        sb.append("   === VIRTUAL THERMAL PAPER ===   \n\n")
        sb.append(alignCenter(storeName.uppercase(), 32)).append("\n")
        sb.append(alignCenter(address, 32)).append("\n")
        sb.append(alignCenter("Tel: $phone", 32)).append("\n")
        sb.append(alignCenter(header, 32)).append("\n")
        sb.append("-".repeat(32)).append("\n")
        
        sb.append("Cashier: $cashier\n")
        sb.append("Payment: $paymentMethod\n")
        sb.append("-".repeat(32)).append("\n")

        for (item in items) {
            val nameLines = wrapText(item.name, 32)
            for (line in nameLines) {
                sb.append(line).append("\n")
            }
            val metricLine = "  ${item.quantity} x ${CurrencyFormatter.formatRupiah(item.price)}"
            val costLine = CurrencyFormatter.formatRupiah(item.subtotal)
            sb.append(metricLine).append(" ".repeat((32 - metricLine.length - costLine.length).coerceAtLeast(1))).append(costLine).append("\n")
        }
        sb.append("-".repeat(32)).append("\n")

        val subStr = CurrencyFormatter.formatRupiah(subtotal)
        sb.append("Subtotal:").append(" ".repeat((32 - 9 - subStr.length).coerceAtLeast(1))).append(subStr).append("\n")
        
        if (discount > 0) {
            val discStr = "-" + CurrencyFormatter.formatRupiah(discount)
            sb.append("Discount:").append(" ".repeat((32 - 9 - discStr.length).coerceAtLeast(1))).append(discStr).append("\n")
        }
        
        val taxStr = CurrencyFormatter.formatRupiah(tax)
        sb.append("Tax:").append(" ".repeat((32 - 4 - taxStr.length).coerceAtLeast(1))).append(taxStr).append("\n")
        
        sb.append("=".repeat(32)).append("\n")
        val totStr = CurrencyFormatter.formatRupiah(total)
        sb.append("TOTAL PAYMENT:").append(" ".repeat((32 - 14 - totStr.length).coerceAtLeast(1))).append(totStr).append("\n")
        sb.append("=".repeat(32)).append("\n")

        val recStr = CurrencyFormatter.formatRupiah(received)
        sb.append("Cash Received:").append(" ".repeat((32 - 14 - recStr.length).coerceAtLeast(1))).append(recStr).append("\n")
        
        val chgStr = CurrencyFormatter.formatRupiah(change)
        sb.append("Change:").append(" ".repeat((32 - 7 - chgStr.length).coerceAtLeast(1))).append(chgStr).append("\n")
        sb.append("-".repeat(32)).append("\n")
        
        sb.append(alignCenter(footer, 32)).append("\n")
        return sb.toString()
    }

    fun alignCenter(text: String, width: Int): String {
        if (text.length >= width) return text.take(width)
        val padSize = (width - text.length) / 2
        return " ".repeat(padSize) + text
    }

    fun wrapText(text: String, lineLength: Int): List<String> {
        if (text.length <= lineLength) return listOf(text)
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()
        for (word in words) {
            if (currentLine.length + word.length + 1 > lineLength) {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder()
                }
                var w = word
                while (w.length > lineLength) {
                    lines.add(w.take(lineLength))
                    w = w.drop(lineLength)
                }
                currentLine.append(w)
            } else {
                if (currentLine.isNotEmpty()) {
                    currentLine.append(" ")
                }
                currentLine.append(word)
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }
}
