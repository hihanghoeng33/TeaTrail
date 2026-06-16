package com.example.coffeebliss.util

import java.text.NumberFormat
import java.util.Locale

/** Formats a numeric amount as Indonesian Rupiah, e.g. 150000.0 -> "Rp150.000". */
fun Double.toRupiah(): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    format.maximumFractionDigits = 0
    return format.format(this).replace("Rp", "Rp").trim()
}
