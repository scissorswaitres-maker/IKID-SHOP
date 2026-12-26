package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE invoiceCode = :invoiceCode LIMIT 1")
    fun observeOrder(invoiceCode: String): Flow<OrderEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query(
        "UPDATE orders SET userPaymentProofPath = :proofPath WHERE invoiceCode = :invoiceCode"
    )
    suspend fun updateUserPaymentProof(invoiceCode: String, proofPath: String)

    @Query(
        "UPDATE orders SET status = :status, receivedAtMillis = :receivedAtMillis WHERE invoiceCode = :invoiceCode"
    )
    suspend fun markReceived(
        invoiceCode: String,
        status: String,
        receivedAtMillis: Long
    )

    @Query(
        """
        UPDATE orders
        SET status = :status,
            paidAtMillis = :paidAtMillis,
            voucherCode = :voucherCode,
            adminRefCode = :adminRefCode,
            adminProofNote = :adminProofNote,
            adminProofImagePath = :adminProofImagePath
        WHERE invoiceCode = :invoiceCode
        """
    )
    suspend fun confirmWithProof(
        invoiceCode: String,
        status: String,
        paidAtMillis: Long,
        voucherCode: String?,
        adminRefCode: String?,
        adminProofNote: String?,
        adminProofImagePath: String?
    )

    @Query(
        "UPDATE orders SET status = :status, paidAtMillis = :paidAtMillis, voucherCode = :voucherCode WHERE invoiceCode = :invoiceCode"
    )
    suspend fun updateOrderStatus(
        invoiceCode: String,
        status: String,
        paidAtMillis: Long?,
        voucherCode: String?
    )

    @Query("DELETE FROM orders WHERE invoiceCode = :invoiceCode")
    suspend fun deleteOrder(invoiceCode: String)
}

@Dao
interface SavedAccountDao {
    @Query("SELECT * FROM saved_accounts ORDER BY updatedAtMillis DESC")
    fun observeAllSaved(): Flow<List<SavedAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: SavedAccountEntity)

    @Query("DELETE FROM saved_accounts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "SELECT * FROM saved_accounts WHERE productId = :productId AND userId = :userId AND IFNULL(zoneId, '') = IFNULL(:zoneId, '') LIMIT 1"
    )
    suspend fun findExisting(productId: String, userId: String, zoneId: String?): SavedAccountEntity?
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_products ORDER BY isPopular DESC, updatedAtMillis DESC")
    fun observeProducts(): Flow<List<CatalogProductEntity>>

    @Query("SELECT * FROM catalog_nominals ORDER BY sortOrder ASC, price ASC")
    fun observeAllNominals(): Flow<List<CatalogNominalEntity>>

    @Query("SELECT COUNT(*) FROM catalog_products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: CatalogProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<CatalogProductEntity>)

    @Query("DELETE FROM catalog_products WHERE id = :productId")
    suspend fun deleteProduct(productId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNominal(nominal: CatalogNominalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNominals(nominals: List<CatalogNominalEntity>)

    @Query("UPDATE catalog_nominals SET price = :newPrice, title = :newTitle WHERE id = :nominalId")
    suspend fun updateNominal(nominalId: String, newTitle: String, newPrice: Int)

    @Query("DELETE FROM catalog_nominals WHERE id = :nominalId")
    suspend fun deleteNominal(nominalId: String)

    @Query("DELETE FROM catalog_nominals WHERE productId = :productId")
    suspend fun deleteNominalsForProduct(productId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM app_notifications")
    suspend fun clearAll()
}
