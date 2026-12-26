package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.NotificationEntity
import com.example.ui.AppScreen
import com.example.ui.MainTab
import com.example.ui.TopupViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoiceScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.PromoScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.KilatTopupTheme
import com.example.util.formatDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KilatTopupTheme {
                KilatTopupApp()
            }
        }
    }
}

@Composable
fun KilatTopupApp(viewModel: TopupViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val storeName by viewModel.storeName.collectAsStateWithLifecycle()
    val paymentConfig by viewModel.paymentConfig.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val flashSaleSecondsLeft by viewModel.flashSaleSecondsLeft.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val savedAccounts by viewModel.savedAccounts.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val checkoutState by viewModel.checkoutState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var showNotificationsDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val pendingOrderCount = remember(orders) { orders.count { it.status == "PENDING" || it.status == "RECEIVED" } }
    val unreadNotifCount = remember(notifications) { notifications.count { !it.isRead } }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                when (screen) {
                    is AppScreen.Tabs -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 600.dp
                            if (useRail) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.statusBars)
                                ) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = tab == selectedTab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {
                                                    TabIcon(tab = tab, selected = selected, actionCount = pendingOrderCount)
                                                },
                                                label = { Text(tab.label) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = ElectricCyan,
                                                    selectedTextColor = ElectricCyan,
                                                    indicatorColor = ElectricCyanContainer,
                                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                    TabContent(
                                        tab = selectedTab,
                                        storeName = storeName,
                                        paymentConfig = paymentConfig,
                                        isAdminLoggedIn = isAdminLoggedIn,
                                        products = products,
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedCategory,
                                        flashSaleSecondsLeft = flashSaleSecondsLeft,
                                        pendingOrderCount = pendingOrderCount,
                                        unreadNotifCount = unreadNotifCount,
                                        orders = orders,
                                        savedAccounts = savedAccounts,
                                        historyQuery = historyQuery,
                                        historyFilter = historyFilter,
                                        viewModel = viewModel,
                                        onOpenNotifications = {
                                            viewModel.markNotificationsRead()
                                            showNotificationsDialog = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                    )
                                }
                            } else {
                                Scaffold(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                    bottomBar = {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                            tonalElevation = 4.dp,
                                            windowInsets = WindowInsets.navigationBars
                                        ) {
                                            MainTab.entries.forEach { tab ->
                                                val selected = tab == selectedTab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { viewModel.selectTab(tab) },
                                                    icon = {
                                                        TabIcon(tab = tab, selected = selected, actionCount = pendingOrderCount)
                                                    },
                                                    label = { Text(tab.label) },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = ElectricCyan,
                                                        selectedTextColor = ElectricCyan,
                                                        indicatorColor = ElectricCyanContainer,
                                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                                )
                                            }
                                        }
                                    }
                                ) { tabPadding ->
                                    TabContent(
                                        tab = selectedTab,
                                        storeName = storeName,
                                        paymentConfig = paymentConfig,
                                        isAdminLoggedIn = isAdminLoggedIn,
                                        products = products,
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedCategory,
                                        flashSaleSecondsLeft = flashSaleSecondsLeft,
                                        pendingOrderCount = pendingOrderCount,
                                        unreadNotifCount = unreadNotifCount,
                                        orders = orders,
                                        savedAccounts = savedAccounts,
                                        historyQuery = historyQuery,
                                        historyFilter = historyFilter,
                                        viewModel = viewModel,
                                        onOpenNotifications = {
                                            viewModel.markNotificationsRead()
                                            showNotificationsDialog = true
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(tabPadding)
                                            .windowInsetsPadding(WindowInsets.statusBars)
                                    )
                                }
                            }
                        }
                    }

                    is AppScreen.ProductDetail -> {
                        val product = products.firstOrNull { it.id == screen.productId }
                            ?: viewModel.findLiveProduct(screen.productId)
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                state = checkoutState,
                                savedAccounts = savedAccounts,
                                onBack = viewModel::navigateBack,
                                onUserIdChange = viewModel::updateUserId,
                                onZoneIdChange = viewModel::updateZoneId,
                                onContactChange = viewModel::updateContactInfo,
                                onToggleSaveAccount = viewModel::toggleSaveAccount,
                                onApplySavedAccount = viewModel::applySavedAccount,
                                onCheckAccount = { viewModel.checkPlayerAccount(product) },
                                onSelectNominal = viewModel::selectNominal,
                                onSelectPayment = viewModel::selectPaymentMethod,
                                onPromoInputChange = viewModel::updatePromoInput,
                                onApplyPromo = viewModel::applyPromoCode,
                                onRemovePromo = viewModel::removePromoCode,
                                onBuyClick = { viewModel.requestCheckoutConfirmation(product) },
                                onConfirmOrder = { viewModel.confirmAndCreateOrder(product) },
                                onDismissConfirm = viewModel::dismissConfirmDialog
                            )
                        }
                    }

                    is AppScreen.Invoice -> {
                        val order = orders.firstOrNull { it.invoiceCode == screen.invoiceCode }
                        InvoiceScreen(
                            order = order,
                            paymentConfig = paymentConfig,
                            onBack = viewModel::navigateBack,
                            onUploadUserProof = viewModel::uploadUserPaymentProof,
                            onSimulateSuccess = viewModel::simulatePaymentSuccess,
                            onSimulateExpired = viewModel::simulateOrderExpired,
                            onOpenAdmin = { viewModel.selectTab(MainTab.ADMIN) },
                            onBuyAgain = { prev ->
                                viewModel.openProduct(
                                    productId = prev.productId,
                                    prefillUserId = prev.targetAccount,
                                    prefillZoneId = prev.zoneId.orEmpty()
                                )
                            },
                            onGoHistory = { viewModel.selectTab(MainTab.HISTORY) },
                            onCopyFeedback = viewModel::showToastMessage
                        )
                    }
                }
            }
        }
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = notifications,
            onDismiss = { showNotificationsDialog = false },
            onClearAll = viewModel::clearNotifications,
            onOpenOrder = { code ->
                showNotificationsDialog = false
                viewModel.openInvoice(code)
            }
        )
    }
}

@Composable
private fun TabContent(
    tab: MainTab,
    storeName: String,
    paymentConfig: com.example.ui.StorePaymentConfig,
    isAdminLoggedIn: Boolean,
    products: List<com.example.data.TopupProduct>,
    searchQuery: String,
    selectedCategory: com.example.data.ProductCategory,
    flashSaleSecondsLeft: Long,
    pendingOrderCount: Int,
    unreadNotifCount: Int,
    orders: List<com.example.data.local.OrderEntity>,
    savedAccounts: List<com.example.data.local.SavedAccountEntity>,
    historyQuery: String,
    historyFilter: String,
    viewModel: TopupViewModel,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (tab) {
        MainTab.HOME -> HomeScreen(
            storeName = storeName,
            products = products,
            searchQuery = searchQuery,
            selectedCategory = selectedCategory,
            flashSaleSecondsLeft = flashSaleSecondsLeft,
            pendingOrderCount = pendingOrderCount,
            unreadNotifCount = unreadNotifCount,
            onSearchChange = viewModel::updateSearchQuery,
            onCategorySelect = viewModel::selectCategory,
            onProductClick = { product -> viewModel.openProduct(product.id) },
            onFlashSaleClick = { deal ->
                viewModel.openProduct(
                    productId = deal.productId,
                    flashSaleNominal = deal.nominal
                )
            },
            onOpenPromo = { viewModel.selectTab(MainTab.PROMO) },
            onOpenHistory = { viewModel.selectTab(MainTab.HISTORY) },
            onOpenNotifications = onOpenNotifications,
            modifier = modifier
        )

        MainTab.HISTORY -> HistoryScreen(
            products = products,
            orders = orders,
            query = historyQuery,
            activeFilter = historyFilter,
            onQueryChange = viewModel::updateHistoryQuery,
            onFilterChange = viewModel::updateHistoryFilter,
            onOrderClick = { order -> viewModel.openInvoice(order.invoiceCode) },
            onStartTopup = { viewModel.selectTab(MainTab.HOME) },
            modifier = modifier
        )

        MainTab.PROMO -> PromoScreen(
            orders = orders,
            savedAccounts = savedAccounts,
            onCopyFeedback = viewModel::showToastMessage,
            onQuickTopup = { saved ->
                viewModel.openProduct(
                    productId = saved.productId,
                    prefillUserId = saved.userId,
                    prefillZoneId = saved.zoneId.orEmpty()
                )
            },
            onDeleteSaved = viewModel::deleteSavedAccount,
            modifier = modifier
        )

        MainTab.ADMIN -> AdminScreen(
            isLoggedIn = isAdminLoggedIn,
            storeName = storeName,
            paymentConfig = paymentConfig,
            products = products,
            orders = orders,
            onLogin = viewModel::loginAdmin,
            onLogout = viewModel::logoutAdmin,
            onUpdateStoreName = viewModel::updateStoreName,
            onUpdatePaymentConfig = viewModel::updatePaymentConfig,
            onUploadStoreQris = viewModel::updateStoreQrisImage,
            onUpdateAdminPassword = viewModel::updateAdminPassword,
            onAddGame = viewModel::addGame,
            onDeleteGame = viewModel::deleteGame,
            onAddNominal = viewModel::addNominal,
            onUpdateNominal = viewModel::updateNominal,
            onDeleteNominal = viewModel::deleteNominal,
            onAcceptOrder = viewModel::adminAcceptOrder,
            onConfirmWithProof = viewModel::adminConfirmAndSendProof,
            onRejectOrder = viewModel::simulateOrderExpired,
            onOpenInvoice = { order -> viewModel.openInvoice(order.invoiceCode) },
            modifier = modifier
        )
    }
}

@Composable
private fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit,
    onOpenOrder: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Notifikasi Pesanan", style = MaterialTheme.typography.titleLarge)
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Hapus", color = ElectricCyan)
                    }
                }
            }
        },
        text = {
            if (notifications.isEmpty()) {
                Text(
                    text = "Belum ada notifikasi. Setiap perubahan status pesanan akan muncul di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenOrder(notif.invoiceCode) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatDateTime(notif.createdAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = ElectricCyan)
            }
        }
    )
}

@Composable
private fun TabIcon(tab: MainTab, selected: Boolean, actionCount: Int) {
    val icon = when (tab) {
        MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        MainTab.HISTORY -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
        MainTab.PROMO -> if (selected) Icons.Rounded.LocalOffer else Icons.Outlined.LocalOffer
        MainTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    }
    if ((tab == MainTab.ADMIN || tab == MainTab.HISTORY) && actionCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = AmberGold,
                    contentColor = Color(0xFF2B1B00)
                ) {
                    Text(actionCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
