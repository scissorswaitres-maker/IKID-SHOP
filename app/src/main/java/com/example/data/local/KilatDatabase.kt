package com.example.data.local

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.R
import com.example.data.CatalogRepository
import com.example.data.InputMode
import com.example.data.NominalItem
import com.example.data.ProductCategory
import com.example.data.TopupProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Database(
    entities = [
        OrderEntity::class,
        SavedAccountEntity::class,
        CatalogProductEntity::class,
        CatalogNominalEntity::class,
        NotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class KilatDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun savedAccountDao(): SavedAccountDao
    abstract fun catalogDao(): CatalogDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: KilatDatabase? = null

        fun getInstance(context: Context): KilatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KilatDatabase::class.java,
                    "tokotopup.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class TopupRepository(private val database: KilatDatabase) {
    private val orderDao = database.orderDao()
    private val savedAccountDao = database.savedAccountDao()
    private val catalogDao = database.catalogDao()
    private val notificationDao = database.notificationDao()

    val allOrders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()
    val allSavedAccounts: Flow<List<SavedAccountEntity>> = savedAccountDao.observeAllSaved()
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.observeAll()

    val allProducts: Flow<List<TopupProduct>> = combine(
        catalogDao.observeProducts(),
        catalogDao.observeAllNominals()
    ) { products, nominals ->
        val byProduct = nominals.groupBy { it.productId }
        products.map { p ->
            TopupProduct(
                id = p.id,
                name = p.name,
                publisher = p.publisher,
                category = runCatching { ProductCategory.valueOf(p.categoryName) }
                    .getOrDefault(ProductCategory.GAME_MOBILE),
                inputMode = runCatching { InputMode.valueOf(p.inputModeName) }
                    .getOrDefault(InputMode.USER_ID_ONLY),
                inputLabel = p.inputLabel,
                inputHint = p.inputHint,
                zoneHint = p.zoneHint,
                helperText = p.helperText,
                badge = p.badge,
                isPopular = p.isPopular,
                coverRes = resolveCoverRes(p.coverResName),
                accentStart = Color(p.accentStartHex.toULong()),
                accentEnd = Color(p.accentEndHex.toULong()),
                iconKey = p.iconKey,
                nominals = byProduct[p.id].orEmpty().map { n ->
                    NominalItem(
                        id = n.id,
                        title = n.title,
                        subtitle = n.subtitle,
                        group = n.groupName,
                        price = n.price,
                        originalPrice = n.originalPrice,
                        tag = n.tag
                    )
                }
            )
        }
    }

    suspend fun ensureSeeded() {
        if (catalogDao.countProducts() > 0) return
        val now = System.currentTimeMillis()
        val productEntities = CatalogRepository.products.mapIndexed { idx, p ->
            CatalogProductEntity(
                id = p.id,
                name = p.name,
                publisher = p.publisher,
                categoryName = p.category.name,
                inputModeName = p.inputMode.name,
                inputLabel = p.inputLabel,
                inputHint = p.inputHint,
                zoneHint = p.zoneHint,
                helperText = p.helperText,
                badge = p.badge,
                isPopular = p.isPopular,
                coverResName = coverNameForRes(p.coverRes),
                accentStartHex = p.accentStart.value.toLong(),
                accentEndHex = p.accentEnd.value.toLong(),
                iconKey = p.iconKey,
                updatedAtMillis = now - idx * 1000L
            )
        }
        val nominalEntities = CatalogRepository.products.flatMap { p ->
            p.nominals.mapIndexed { idx, n ->
                CatalogNominalEntity(
                    id = n.id,
                    productId = p.id,
                    title = n.title,
                    subtitle = n.subtitle,
                    groupName = n.group,
                    price = n.price,
                    originalPrice = n.originalPrice,
                    tag = n.tag,
                    sortOrder = idx
                )
            }
        }
        catalogDao.upsertProducts(productEntities)
        catalogDao.upsertNominals(nominalEntities)
    }

    suspend fun addProduct(
        name: String,
        publisher: String,
        category: ProductCategory,
        inputMode: InputMode,
        firstNominalTitle: String,
        firstNominalPrice: Int
    ) {
        val slug = "game_${System.currentTimeMillis()}"
        val inputLabel = when (inputMode) {
            InputMode.USER_AND_ZONE -> "User ID & Server ID"
            InputMode.USER_ID_ONLY -> "User ID"
            InputMode.RIOT_ID -> "Riot ID"
            InputMode.PHONE_NUMBER -> "Nomor HP"
            InputMode.EMAIL_ONLY -> "Email Penerima"
        }
        val entity = CatalogProductEntity(
            id = slug,
            name = name.trim(),
            publisher = publisher.trim().ifBlank { "Publisher" },
            categoryName = category.name,
            inputModeName = inputMode.name,
            inputLabel = inputLabel,
            inputHint = if (inputMode == InputMode.PHONE_NUMBER) "081234567890" else "Masukkan ID tujuan",
            zoneHint = if (inputMode == InputMode.USER_AND_ZONE) "Server ID" else null,
            helperText = "Pastikan data akun sudah benar sebelum melakukan pembayaran.",
            badge = "BARU",
            isPopular = true,
            coverResName = null,
            accentStartHex = Color(0xFF0EA5E9).value.toLong(),
            accentEndHex = Color(0xFF0F172A).value.toLong(),
            iconKey = when (category) {
                ProductCategory.WALLET_PULSA -> "wallet"
                ProductCategory.VOUCHER -> "voucher"
                ProductCategory.GAME_PC -> "fps"
                else -> "moba"
            },
            updatedAtMillis = System.currentTimeMillis()
        )
        catalogDao.upsertProduct(entity)
        catalogDao.upsertNominal(
            CatalogNominalEntity(
                id = "nom_${System.currentTimeMillis()}",
                productId = slug,
                title = firstNominalTitle.trim(),
                subtitle = "Proses instan",
                groupName = "Reguler",
                price = firstNominalPrice,
                originalPrice = null,
                tag = null,
                sortOrder = 0
            )
        )
    }

    suspend fun deleteProduct(productId: String) {
        catalogDao.deleteNominalsForProduct(productId)
        catalogDao.deleteProduct(productId)
    }

    suspend fun addNominal(productId: String, title: String, price: Int) {
        catalogDao.upsertNominal(
            CatalogNominalEntity(
                id = "nom_${System.currentTimeMillis()}",
                productId = productId,
                title = title.trim(),
                subtitle = "Update terbaru",
                groupName = "Reguler",
                price = price,
                originalPrice = null,
                tag = null,
                sortOrder = 99
            )
        )
    }

    suspend fun updateNominal(nominalId: String, title: String, price: Int) {
        catalogDao.updateNominal(nominalId, title.trim(), price)
    }

    suspend fun deleteNominal(nominalId: String) {
        catalogDao.deleteNominal(nominalId)
    }

    suspend fun saveOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
    }

    suspend fun attachUserPaymentProof(invoiceCode: String, proofPath: String) {
        orderDao.updateUserPaymentProof(invoiceCode, proofPath)
    }

    suspend fun adminAcceptOrder(invoiceCode: String) {
        orderDao.markReceived(
            invoiceCode = invoiceCode,
            status = "RECEIVED",
            receivedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun adminConfirmAndSendProof(
        invoiceCode: String,
        voucherCode: String?,
        refCode: String,
        proofNote: String,
        proofImagePath: String?
    ) {
        orderDao.confirmWithProof(
            invoiceCode = invoiceCode,
            status = "SUCCESS",
            paidAtMillis = System.currentTimeMillis(),
            voucherCode = voucherCode,
            adminRefCode = refCode.trim().ifBlank { null },
            adminProofNote = proofNote.trim().ifBlank { null },
            adminProofImagePath = proofImagePath
        )
    }

    suspend fun markOrderExpired(invoiceCode: String) {
        orderDao.updateOrderStatus(
            invoiceCode = invoiceCode,
            status = "EXPIRED",
            paidAtMillis = null,
            voucherCode = null
        )
    }

    suspend fun pushNotification(invoiceCode: String, title: String, message: String) {
        notificationDao.insert(
            NotificationEntity(
                invoiceCode = invoiceCode,
                title = title,
                message = message,
                createdAtMillis = System.currentTimeMillis(),
                isRead = false
            )
        )
    }

    suspend fun markNotificationsRead() {
        notificationDao.markAllRead()
    }

    suspend fun clearNotifications() {
        notificationDao.clearAll()
    }

    suspend fun upsertSavedAccount(
        productId: String,
        productName: String,
        userId: String,
        zoneId: String?,
        label: String
    ) {
        val existing = savedAccountDao.findExisting(productId, userId, zoneId)
        val entry = SavedAccountEntity(
            id = existing?.id ?: 0L,
            productId = productId,
            productName = productName,
            accountLabel = label.ifBlank { userId },
            userId = userId,
            zoneId = zoneId?.takeIf { it.isNotBlank() },
            updatedAtMillis = System.currentTimeMillis()
        )
        savedAccountDao.upsert(entry)
    }

    suspend fun deleteSavedAccount(id: Long) {
        savedAccountDao.deleteById(id)
    }

    private fun resolveCoverRes(name: String?): Int? = when (name) {
        "img_game_moba" -> R.drawable.img_game_moba
        "img_game_battle" -> R.drawable.img_game_battle
        "img_game_rpg" -> R.drawable.img_game_rpg
        else -> null
    }

    private fun coverNameForRes(res: Int?): String? = when (res) {
        R.drawable.img_game_moba -> "img_game_moba"
        R.drawable.img_game_battle -> "img_game_battle"
        R.drawable.img_game_rpg -> "img_game_rpg"
        else -> null
    }
}
