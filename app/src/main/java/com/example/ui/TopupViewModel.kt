package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogRepository
import com.example.data.InputMode
import com.example.data.NominalItem
import com.example.data.PaymentMethod
import com.example.data.ProductCategory
import com.example.data.PromoCode
import com.example.data.TopupProduct
import com.example.data.local.KilatDatabase
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SavedAccountEntity
import com.example.data.local.TopupRepository
import com.example.util.formatRupiah
import com.example.util.generateDemoNickname
import com.example.util.generateDemoVoucherCode
import com.example.util.generateInvoiceCode
import com.example.util.generatePaymentCode
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab(val label: String) {
    HOME("Beranda"),
    HISTORY("Pesanan"),
    PROMO("Promo"),
    ADMIN("Admin")
}

sealed interface AppScreen {
    data object Tabs : AppScreen
    data class ProductDetail(
        val productId: String,
        val preselectedNominalId: String? = null,
        val overridePrice: Int? = null
    ) : AppScreen

    data class Invoice(val invoiceCode: String) : AppScreen
}

data class CheckoutUiState(
    val userId: String = "",
    val zoneId: String = "",
    val contactInfo: String = "",
    val accountNickname: String? = null,
    val accountCheckMessage: String? = null,
    val isCheckingAccount: Boolean = false,
    val saveAccountChecked: Boolean = true,
    val selectedNominal: NominalItem? = null,
    val selectedPayment: PaymentMethod = CatalogRepository.paymentMethods.first(),
    val promoInput: String = "",
    val appliedPromo: PromoCode? = null,
    val promoFeedback: String? = null,
    val promoIsError: Boolean = false,
    val showConfirmDialog: Boolean = false,
    val validationError: String? = null
) {
    val subtotal: Int get() = selectedNominal?.price ?: 0
    val fee: Int get() = if (selectedNominal != null) selectedPayment.calculateFee(subtotal) else 0
    val discount: Int get() = appliedPromo?.computeDiscount(subtotal) ?: 0
    val total: Int get() = maxOf(0, subtotal + fee - discount)
}

data class StorePaymentConfig(
    val accountHolder: String = "Toko TopUp Official",
    val bankAccountInfo: String = "BCA 1234567890",
    val ewalletNumber: String = "0812-3456-7890",
    val qrisImagePath: String? = null
)

class TopupViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("tokotopup_prefs", Context.MODE_PRIVATE)
    private val repository = TopupRepository(KilatDatabase.getInstance(application))

    val products: StateFlow<List<TopupProduct>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogRepository.products)

    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedAccounts: StateFlow<List<SavedAccountEntity>> = repository.allSavedAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _storeName = MutableStateFlow(prefs.getString("store_name", "Toko TopUp") ?: "Toko TopUp")
    val storeName: StateFlow<String> = _storeName.asStateFlow()

    private val _paymentConfig = MutableStateFlow(
        StorePaymentConfig(
            accountHolder = prefs.getString("pay_holder", "Toko TopUp Official") ?: "Toko TopUp Official",
            bankAccountInfo = prefs.getString("pay_bank", "BCA 1234567890") ?: "BCA 1234567890",
            ewalletNumber = prefs.getString("pay_ewallet", "0812-3456-7890") ?: "0812-3456-7890",
            qrisImagePath = prefs.getString("pay_qris_path", null)
        )
    )
    val paymentConfig: StateFlow<StorePaymentConfig> = _paymentConfig.asStateFlow()

    private val _adminPassword = MutableStateFlow(prefs.getString("admin_password", "admin123") ?: "admin123")
    val adminPassword: StateFlow<String> = _adminPassword.asStateFlow()

    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Tabs))
    val currentScreen: StateFlow<AppScreen> = _screenStack
        .let { stackFlow ->
            val out = MutableStateFlow<AppScreen>(AppScreen.Tabs)
            viewModelScope.launch {
                stackFlow.collect { out.value = it.lastOrNull() ?: AppScreen.Tabs }
            }
            out
        }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    private val _historyFilter = MutableStateFlow("ALL")
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    private val _flashSaleSecondsLeft = MutableStateFlow(2L * 3600L + 44L * 60L + 19L)
    val flashSaleSecondsLeft: StateFlow<Long> = _flashSaleSecondsLeft.asStateFlow()

    private val _checkoutState = MutableStateFlow(CheckoutUiState())
    val checkoutState: StateFlow<CheckoutUiState> = _checkoutState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _flashSaleSecondsLeft.update { current ->
                    if (current > 1L) current - 1L else 4L * 3600L
                }
            }
        }
    }

    fun findLiveProduct(productId: String): TopupProduct? =
        products.value.firstOrNull { it.id == productId } ?: CatalogRepository.findProduct(productId)

    fun loginAdmin(inputPassword: String): Boolean {
        val ok = inputPassword.trim() == _adminPassword.value
        if (ok) {
            _isAdminLoggedIn.value = true
            _snackbarMessage.value = "Berhasil login sebagai Admin"
        }
        return ok
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
        _snackbarMessage.value = "Admin keluar"
    }

    fun updateAdminPassword(newPassword: String) {
        val cleaned = newPassword.trim()
        if (cleaned.length < 4) {
            _snackbarMessage.value = "Password admin minimal 4 karakter"
            return
        }
        prefs.edit().putString("admin_password", cleaned).apply()
        _adminPassword.value = cleaned
        _snackbarMessage.value = "Password admin berhasil diperbarui"
    }

    fun updateStoreName(newName: String) {
        val cleaned = newName.trim().ifBlank { "Toko TopUp" }.take(28)
        prefs.edit().putString("store_name", cleaned).apply()
        _storeName.value = cleaned
        _snackbarMessage.value = "Nama toko diubah menjadi $cleaned"
    }

    fun updatePaymentConfig(holder: String, bankInfo: String, ewallet: String) {
        val h = holder.trim().ifBlank { "Toko TopUp Official" }
        val b = bankInfo.trim().ifBlank { "BCA 1234567890" }
        val e = ewallet.trim().ifBlank { "0812-3456-7890" }
        prefs.edit()
            .putString("pay_holder", h)
            .putString("pay_bank", b)
            .putString("pay_ewallet", e)
            .apply()
        _paymentConfig.update { it.copy(accountHolder = h, bankAccountInfo = b, ewalletNumber = e) }
        _snackbarMessage.value = "Info rekening & e-wallet disimpan"
    }

    fun updateStoreQrisImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = copyImageToInternalStorage(uri, "store_qris")
            if (savedPath != null) {
                prefs.edit().putString("pay_qris_path", savedPath).apply()
                _paymentConfig.update { it.copy(qrisImagePath = savedPath) }
                _snackbarMessage.value = "Gambar QRIS toko diperbarui!"
            } else {
                _snackbarMessage.value = "Gagal membaca gambar QRIS"
            }
        }
    }

    fun addGame(
        name: String,
        publisher: String,
        category: ProductCategory,
        inputMode: InputMode,
        firstNominalTitle: String,
        firstNominalPrice: Int
    ) {
        if (name.isBlank() || firstNominalTitle.isBlank() || firstNominalPrice <= 0) {
            _snackbarMessage.value = "Lengkapi nama game, nominal, dan harga yang valid"
            return
        }
        viewModelScope.launch {
            repository.addProduct(name, publisher, category, inputMode, firstNominalTitle, firstNominalPrice)
            _snackbarMessage.value = "Game \"$name\" ditambahkan ke katalog!"
        }
    }

    fun deleteGame(productId: String, name: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            _snackbarMessage.value = "Game \"$name\" dihapus"
        }
    }

    fun addNominal(productId: String, title: String, price: Int) {
        if (title.isBlank() || price <= 0) {
            _snackbarMessage.value = "Isi nama nominal dan harga yang valid"
            return
        }
        viewModelScope.launch {
            repository.addNominal(productId, title, price)
            _snackbarMessage.value = "Nominal baru ditambahkan"
        }
    }

    fun updateNominal(nominalId: String, title: String, price: Int) {
        if (title.isBlank() || price <= 0) {
            _snackbarMessage.value = "Isi nama nominal dan harga yang valid"
            return
        }
        viewModelScope.launch {
            repository.updateNominal(nominalId, title, price)
            _snackbarMessage.value = "Harga diperbarui"
        }
    }

    fun deleteNominal(nominalId: String) {
        viewModelScope.launch {
            repository.deleteNominal(nominalId)
            _snackbarMessage.value = "Nominal dihapus"
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _screenStack.value = listOf(AppScreen.Tabs)
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun selectCategory(cat: ProductCategory) {
        _selectedCategory.value = cat
    }

    fun updateHistoryFilter(filter: String) {
        _historyFilter.value = filter
    }

    fun updateHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showToastMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    fun openProduct(
        productId: String,
        preselectedNominalId: String? = null,
        flashSaleNominal: NominalItem? = null,
        prefillUserId: String = "",
        prefillZoneId: String = ""
    ) {
        val product = findLiveProduct(productId) ?: return
        val nominal = flashSaleNominal
            ?: product.nominals.firstOrNull { it.id == preselectedNominalId }
            ?: product.nominals.firstOrNull()

        _checkoutState.value = CheckoutUiState(
            userId = prefillUserId,
            zoneId = prefillZoneId,
            selectedNominal = nominal,
            selectedPayment = CatalogRepository.paymentMethods.first()
        )
        _screenStack.update { stack ->
            stack + AppScreen.ProductDetail(
                productId = product.id,
                preselectedNominalId = nominal?.id,
                overridePrice = flashSaleNominal?.price
            )
        }
    }

    fun openInvoice(invoiceCode: String) {
        _screenStack.update { stack -> stack + AppScreen.Invoice(invoiceCode) }
    }

    fun navigateBack() {
        _screenStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else listOf(AppScreen.Tabs)
        }
    }

    fun updateUserId(value: String) {
        _checkoutState.update {
            it.copy(
                userId = value,
                accountNickname = null,
                accountCheckMessage = null,
                validationError = null
            )
        }
    }

    fun updateZoneId(value: String) {
        _checkoutState.update {
            it.copy(
                zoneId = value,
                accountNickname = null,
                accountCheckMessage = null,
                validationError = null
            )
        }
    }

    fun updateContactInfo(value: String) {
        _checkoutState.update { it.copy(contactInfo = value) }
    }

    fun toggleSaveAccount(checked: Boolean) {
        _checkoutState.update { it.copy(saveAccountChecked = checked) }
    }

    fun applySavedAccount(account: SavedAccountEntity) {
        _checkoutState.update {
            it.copy(
                userId = account.userId,
                zoneId = account.zoneId.orEmpty(),
                accountNickname = account.accountLabel,
                accountCheckMessage = "Akun tersimpan dipilih",
                validationError = null
            )
        }
    }

    fun selectNominal(nominal: NominalItem) {
        _checkoutState.update { current ->
            val currentPromo = current.appliedPromo
            val promoStillValid = currentPromo != null && nominal.price >= currentPromo.minSpend
            current.copy(
                selectedNominal = nominal,
                validationError = null,
                appliedPromo = if (promoStillValid) currentPromo else null,
                promoFeedback = if (currentPromo != null && !promoStillValid) {
                    "Minimal belanja promo ${currentPromo.code} adalah ${formatRupiah(currentPromo.minSpend)}"
                } else {
                    current.promoFeedback
                },
                promoIsError = currentPromo != null && !promoStillValid
            )
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _checkoutState.update { it.copy(selectedPayment = method) }
    }

    fun updatePromoInput(value: String) {
        _checkoutState.update { it.copy(promoInput = value.uppercase(), promoFeedback = null, promoIsError = false) }
    }

    fun applyPromoCode() {
        val state = _checkoutState.value
        val code = state.promoInput.trim()
        if (code.isEmpty()) {
            _checkoutState.update {
                it.copy(appliedPromo = null, promoFeedback = "Masukkan kode promo terlebih dahulu", promoIsError = true)
            }
            return
        }
        val promo = CatalogRepository.findPromo(code)
        if (promo == null) {
            _checkoutState.update {
                it.copy(appliedPromo = null, promoFeedback = "Kode promo tidak ditemukan", promoIsError = true)
            }
            return
        }
        if (state.subtotal < promo.minSpend) {
            _checkoutState.update {
                it.copy(
                    appliedPromo = null,
                    promoFeedback = "Minimal belanja ${formatRupiah(promo.minSpend)} untuk ${promo.code}",
                    promoIsError = true
                )
            }
            return
        }
        val cut = promo.computeDiscount(state.subtotal)
        _checkoutState.update {
            it.copy(
                appliedPromo = promo,
                promoFeedback = "Hemat ${formatRupiah(cut)} berhasil diterapkan!",
                promoIsError = false
            )
        }
    }

    fun removePromoCode() {
        _checkoutState.update {
            it.copy(appliedPromo = null, promoInput = "", promoFeedback = null, promoIsError = false)
        }
    }

    fun checkPlayerAccount(product: TopupProduct) {
        val state = _checkoutState.value
        val error = validateTargetAccount(product, state.userId, state.zoneId)
        if (error != null) {
            _checkoutState.update { it.copy(validationError = error, accountNickname = null, accountCheckMessage = null) }
            return
        }
        viewModelScope.launch {
            _checkoutState.update { it.copy(isCheckingAccount = true, validationError = null, accountCheckMessage = null) }
            delay(450L)
            val nick = generateDemoNickname(product.id, state.userId)
            _checkoutState.update {
                it.copy(
                    isCheckingAccount = false,
                    accountNickname = nick,
                    accountCheckMessage = "Akun terverifikasi (simulasi): $nick"
                )
            }
        }
    }

    fun requestCheckoutConfirmation(product: TopupProduct) {
        val state = _checkoutState.value
        val error = validateTargetAccount(product, state.userId, state.zoneId)
        if (error != null) {
            _checkoutState.update { it.copy(validationError = error) }
            return
        }
        if (state.selectedNominal == null) {
            _checkoutState.update { it.copy(validationError = "Pilih nominal top-up terlebih dahulu.") }
            return
        }
        _checkoutState.update { it.copy(showConfirmDialog = true, validationError = null) }
    }

    fun dismissConfirmDialog() {
        _checkoutState.update { it.copy(showConfirmDialog = false) }
    }

    fun confirmAndCreateOrder(product: TopupProduct) {
        val state = _checkoutState.value
        val nominal = state.selectedNominal ?: return
        val now = System.currentTimeMillis()
        val invoice = generateInvoiceCode(now)
        val paymentCode = generatePaymentCode(state.selectedPayment.id, invoice)

        val order = OrderEntity(
            invoiceCode = invoice,
            productId = product.id,
            productName = product.name,
            nominalTitle = nominal.title,
            targetAccount = state.userId.trim(),
            zoneId = state.zoneId.trim().takeIf { it.isNotEmpty() },
            contactInfo = state.contactInfo.trim(),
            paymentMethodId = state.selectedPayment.id,
            paymentMethodName = state.selectedPayment.name,
            paymentGroup = state.selectedPayment.group.name,
            paymentCode = paymentCode,
            subtotal = state.subtotal,
            fee = state.fee,
            discount = state.discount,
            promoCode = state.appliedPromo?.code,
            totalAmount = state.total,
            status = "PENDING",
            voucherCode = null,
            createdAtMillis = now,
            expiresAtMillis = now + 30L * 60L * 1000L
        )

        viewModelScope.launch {
            repository.saveOrder(order)
            repository.pushNotification(
                invoiceCode = invoice,
                title = "Order Dibuat (Pending)",
                message = "Pesanan ${product.name} (${nominal.title}) siap dibayar. Upload bukti setelah transfer."
            )
            if (state.saveAccountChecked) {
                val label = state.accountNickname ?: state.userId.trim()
                repository.upsertSavedAccount(
                    productId = product.id,
                    productName = product.name,
                    userId = state.userId.trim(),
                    zoneId = state.zoneId.trim().takeIf { it.isNotEmpty() },
                    label = label
                )
            }
            _checkoutState.update { it.copy(showConfirmDialog = false) }
            _screenStack.value = listOf(AppScreen.Tabs, AppScreen.Invoice(invoice))
            _snackbarMessage.value = "Pesanan $invoice berhasil dibuat"
        }
    }

    fun uploadUserPaymentProof(order: OrderEntity, imageUri: Uri) {
        viewModelScope.launch {
            val savedPath = copyImageToInternalStorage(imageUri, "user_${order.invoiceCode}")
            if (savedPath != null) {
                repository.attachUserPaymentProof(order.invoiceCode, savedPath)
                repository.pushNotification(
                    invoiceCode = order.invoiceCode,
                    title = "Bukti Bayar Terkirim",
                    message = "Bukti pembayaran untuk ${order.invoiceCode} sudah diterima dan menunggu cek admin."
                )
                _snackbarMessage.value = "Bukti bayar berhasil diupload!"
            } else {
                _snackbarMessage.value = "Gagal membaca file gambar"
            }
        }
    }

    fun adminAcceptOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.adminAcceptOrder(order.invoiceCode)
            repository.pushNotification(
                invoiceCode = order.invoiceCode,
                title = "Pesanan Diproses Admin",
                message = "${order.productName} (${order.nominalTitle}) sedang diproses oleh admin."
            )
            _snackbarMessage.value = "Status diubah ke Diproses"
        }
    }

    fun adminConfirmAndSendProof(
        order: OrderEntity,
        refCode: String,
        proofNote: String,
        proofImageUri: Uri?
    ) {
        viewModelScope.launch {
            val savedPath = if (proofImageUri != null) {
                copyImageToInternalStorage(proofImageUri, "admin_${order.invoiceCode}")
            } else {
                order.adminProofImagePath
            }
            val product = findLiveProduct(order.productId)
            val voucher = if (product?.inputMode == InputMode.EMAIL_ONLY) {
                order.voucherCode ?: generateDemoVoucherCode(order.productId, order.invoiceCode)
            } else {
                order.voucherCode
            }
            val finalRef = refCode.ifBlank { "SN-${order.invoiceCode.takeLast(6)}" }
            repository.adminConfirmAndSendProof(
                invoiceCode = order.invoiceCode,
                voucherCode = voucher,
                refCode = finalRef,
                proofNote = proofNote.ifBlank { "${order.nominalTitle} telah dikirim ke akun ${order.targetAccount}." },
                proofImagePath = savedPath
            )
            repository.pushNotification(
                invoiceCode = order.invoiceCode,
                title = "Top-Up Sukses!",
                message = "Pesanan ${order.invoiceCode} selesai. SN: $finalRef. Ketuk untuk lihat bukti."
            )
            _snackbarMessage.value = "Bukti dikirim & status menjadi Sukses!"
        }
    }

    fun simulatePaymentSuccess(order: OrderEntity) {
        adminConfirmAndSendProof(
            order = order,
            refCode = "SN-${order.invoiceCode.takeLast(6)}",
            proofNote = "Konfirmasi pembayaran berhasil (simulasi). Item telah masuk ke akun tujuan.",
            proofImageUri = null
        )
    }

    fun simulateOrderExpired(invoiceCode: String) {
        viewModelScope.launch {
            repository.markOrderExpired(invoiceCode)
            repository.pushNotification(
                invoiceCode = invoiceCode,
                title = "Pesanan Gagal / Ditolak",
                message = "Pesanan $invoiceCode ditandai gagal atau kedaluwarsa."
            )
            _snackbarMessage.value = "Status diubah ke Gagal"
        }
    }

    fun deleteSavedAccount(id: Long) {
        viewModelScope.launch {
            repository.deleteSavedAccount(id)
            _snackbarMessage.value = "ID tersimpan dihapus"
        }
    }

    private suspend fun copyImageToInternalStorage(uri: Uri, prefix: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(getApplication<Application>().filesDir, "proofs").apply { mkdirs() }
                val target = File(dir, "proof_${prefix}_${System.currentTimeMillis()}.jpg")
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                if (target.exists() && target.length() > 0L) target.absolutePath else null
            }.getOrNull()
        }

    private fun validateTargetAccount(product: TopupProduct, userId: String, zoneId: String): String? {
        val cleanId = userId.trim()
        val cleanZone = zoneId.trim()
        if (cleanId.isEmpty()) return "Harap isi ${product.inputLabel} terlebih dahulu."
        return when (product.inputMode) {
            InputMode.USER_AND_ZONE -> {
                if (cleanId.length < 4) "User ID terlalu pendek."
                else if (cleanZone.isEmpty()) "Harap isi Zone / Server ID."
                else null
            }
            InputMode.USER_ID_ONLY -> if (cleanId.length < 5) "Player ID minimal 5 karakter." else null
            InputMode.RIOT_ID -> if (!cleanId.contains("#")) "Format Riot ID harus Username#Tag (contoh: Player#ID1)." else null
            InputMode.PHONE_NUMBER -> if (cleanId.length < 9 || !cleanId.all { it.isDigit() }) "Masukkan nomor HP yang valid (angka 9-14 digit)." else null
            InputMode.EMAIL_ONLY -> if (!cleanId.contains("@") || !cleanId.contains(".")) "Masukkan alamat email yang valid." else null
        }
    }
}
