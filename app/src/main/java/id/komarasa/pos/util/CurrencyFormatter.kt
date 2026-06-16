package id.komarasa.pos.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {
    fun formatRupiah(amount: Long): String {
        val decFormat = DecimalFormat("#,###")
        val symbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
            groupingSeparator = '.'
        }
        decFormat.decimalFormatSymbols = symbols
        return "Rp " + decFormat.format(amount)
    }
}
