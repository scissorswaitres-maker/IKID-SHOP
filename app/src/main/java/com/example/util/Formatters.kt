package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val indonesiaLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Int): String {
    val nf = NumberFormat.getNumberInstance(indonesiaLocale)
    nf.maximumFractionDigits = 0
    return "Rp ${nf.format(amount)}"
}

fun formatDateTime(epochMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale)
    return "${sdf.format(Date(epochMillis))} WIB"
}

fun formatCountdown(remainingSeconds: Long): Triple<String, String, String> {
    val clamped = maxOf(0L, remainingSeconds)
    val h = clamped / 3600
    val m = (clamped % 3600) / 60
    val s = clamped % 60
    return Triple(
        h.toString().padStart(2, '0'),
        m.toString().padStart(2, '0'),
        s.toString().padStart(2, '0')
    )
}

fun generateInvoiceCode(nowMillis: Long = System.currentTimeMillis()): String {
    val datePart = SimpleDateFormat("yyMMdd", indonesiaLocale).format(Date(nowMillis))
    val suffix = (abs(nowMillis % 9000) + 1000).toString()
    return "KLT-$datePart-$suffix"
}

fun generatePaymentCode(methodId: String, invoiceCode: String): String {
    val hash = abs(invoiceCode.hashCode()).toString().padStart(8, '4').take(8)
    return when (methodId) {
        "bca_va" -> "88010$hash"
        "mandiri_va" -> "89508$hash"
        "bri_va" -> "12809$hash"
        "bni_va" -> "98812$hash"
        "alfamart" -> "ALF$hash"
        "indomaret" -> "IDM$hash"
        else -> "KLTQR$hash"
    }
}

fun generateDemoVoucherCode(productId: String, invoiceCode: String): String {
    val seed = abs((productId + invoiceCode).hashCode()).toString(16).uppercase().padStart(12, 'A')
    return "${seed.substring(0, 4)}-${seed.substring(4, 8)}-${seed.substring(8, 12)}"
}

fun generateDemoNickname(productId: String, userId: String): String {
    val prefixes = listOf("Ksatria", "Shadow", "Vortex", "Naga", "Zeph", "Raka", "Sora", "Aldo")
    val suffixes = listOf("ID", "Pro", "X", "99", "SG", "GG", "Ace", "KLT")
    val seed = abs((productId + userId).hashCode())
    return "${prefixes[seed % prefixes.size]}${suffixes[(seed / 7) % suffixes.size]}"
}
