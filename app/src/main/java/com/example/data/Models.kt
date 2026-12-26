package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class ProductCategory(val label: String) {
    ALL("Semua"),
    GAME_MOBILE("Game Mobile"),
    GAME_PC("Game PC"),
    VOUCHER("Voucher"),
    WALLET_PULSA("E-Wallet & Pulsa")
}

enum class InputMode {
    USER_AND_ZONE,
    USER_ID_ONLY,
    RIOT_ID,
    PHONE_NUMBER,
    EMAIL_ONLY
}

enum class PaymentGroup(val label: String, val badge: String? = null) {
    QRIS("QRIS (Semua E-Wallet & Bank)", "TERMURAH"),
    EWALLET("E-Wallet", "INSTAN"),
    VIRTUAL_ACCOUNT("Virtual Account", "OTOMATIS"),
    RETAIL("Gerai Retail", null)
}

enum class OrderStatus(val label: String) {
    PENDING("Menunggu Bayar"),
    SUCCESS("Berhasil"),
    EXPIRED("Kedaluwarsa")
}

data class TopupProduct(
    val id: String,
    val name: String,
    val publisher: String,
    val category: ProductCategory,
    val inputMode: InputMode,
    val inputLabel: String,
    val inputHint: String,
    val zoneHint: String? = null,
    val helperText: String,
    val badge: String? = null,
    val isPopular: Boolean = false,
    @DrawableRes val coverRes: Int? = null,
    val accentStart: Color,
    val accentEnd: Color,
    val iconKey: String,
    val nominals: List<NominalItem>
)

data class NominalItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val group: String = "Reguler",
    val price: Int,
    val originalPrice: Int? = null,
    val tag: String? = null
)

data class FlashSaleItem(
    val id: String,
    val productId: String,
    val productName: String,
    val nominal: NominalItem,
    val soldPercent: Float,
    val remainingStock: Int,
    @DrawableRes val coverRes: Int? = null,
    val accentStart: Color,
    val accentEnd: Color,
    val iconKey: String
)

data class PaymentMethod(
    val id: String,
    val name: String,
    val subtitle: String,
    val group: PaymentGroup,
    val feeFlat: Int,
    val feePercent: Double = 0.0,
    val promoTag: String? = null,
    val accentColor: Color
) {
    fun calculateFee(subtotal: Int): Int {
        val percentFee = (subtotal * feePercent).toInt()
        return feeFlat + percentFee
    }
}

data class PromoCode(
    val code: String,
    val title: String,
    val description: String,
    val minSpend: Int,
    val discountPercent: Int = 0,
    val maxDiscount: Int = 0,
    val flatDiscount: Int = 0,
    val validUntil: String,
    val badge: String
) {
    fun computeDiscount(subtotal: Int): Int {
        if (subtotal < minSpend) return 0
        return if (flatDiscount > 0) {
            minOf(flatDiscount, subtotal)
        } else {
            val raw = (subtotal * discountPercent) / 100
            if (maxDiscount > 0) minOf(raw, maxDiscount) else raw
        }
    }
}
