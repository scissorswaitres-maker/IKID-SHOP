package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val invoiceCode: String,
    val productId: String,
    val productName: String,
    val nominalTitle: String,
    val targetAccount: String,
    val zoneId: String?,
    val contactInfo: String,
    val paymentMethodId: String,
    val paymentMethodName: String,
    val paymentGroup: String,
    val paymentCode: String,
    val subtotal: Int,
    val fee: Int,
    val discount: Int,
    val promoCode: String?,
    val totalAmount: Int,
    val status: String, // PENDING | RECEIVED (Diproses) | SUCCESS (Sukses) | EXPIRED (Gagal)
    val voucherCode: String?,
    val createdAtMillis: Long,
    val expiresAtMillis: Long,
    val receivedAtMillis: Long? = null,
    val paidAtMillis: Long? = null,
    val userPaymentProofPath: String? = null,
    val adminRefCode: String? = null,
    val adminProofNote: String? = null,
    val adminProofImagePath: String? = null
)

@Entity(tableName = "saved_accounts")
data class SavedAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val productName: String,
    val accountLabel: String,
    val userId: String,
    val zoneId: String?,
    val updatedAtMillis: Long
)

@Entity(tableName = "catalog_products")
data class CatalogProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val publisher: String,
    val categoryName: String,
    val inputModeName: String,
    val inputLabel: String,
    val inputHint: String,
    val zoneHint: String?,
    val helperText: String,
    val badge: String?,
    val isPopular: Boolean,
    val coverResName: String?,
    val accentStartHex: Long,
    val accentEndHex: Long,
    val iconKey: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "catalog_nominals")
data class CatalogNominalEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val title: String,
    val subtitle: String?,
    val groupName: String,
    val price: Int,
    val originalPrice: Int?,
    val tag: String?,
    val sortOrder: Int
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceCode: String,
    val title: String,
    val message: String,
    val createdAtMillis: Long,
    val isRead: Boolean = false
)
