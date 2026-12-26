package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.InputMode
import com.example.data.ProductCategory
import com.example.data.TopupProduct
import com.example.data.local.OrderEntity
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import java.io.File

private enum class AdminSection(val label: String) {
    ORDERS("Pesanan"),
    CATALOG("Game & Harga"),
    SETTINGS("Pengaturan")
}

private val adminFilters = listOf(
    "ACTIONABLE" to "Perlu Cek",
    "ALL" to "Semua",
    "SUCCESS" to "Sukses",
    "EXPIRED" to "Gagal"
)

@Composable
fun AdminScreen(
    isLoggedIn: Boolean,
    storeName: String,
    paymentConfig: com.example.ui.StorePaymentConfig,
    products: List<TopupProduct>,
    orders: List<OrderEntity>,
    onLogin: (String) -> Boolean,
    onLogout: () -> Unit,
    onUpdateStoreName: (String) -> Unit,
    onUpdatePaymentConfig: (String, String, String) -> Unit,
    onUploadStoreQris: (Uri) -> Unit,
    onUpdateAdminPassword: (String) -> Unit,
    onAddGame: (String, String, ProductCategory, InputMode, String, Int) -> Unit,
    onDeleteGame: (String, String) -> Unit,
    onAddNominal: (String, String, Int) -> Unit,
    onUpdateNominal: (String, String, Int) -> Unit,
    onDeleteNominal: (String) -> Unit,
    onAcceptOrder: (OrderEntity) -> Unit,
    onConfirmWithProof: (OrderEntity, String, String, Uri?) -> Unit,
    onRejectOrder: (String) -> Unit,
    onOpenInvoice: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isLoggedIn) {
        AdminLoginGate(onLogin = onLogin, modifier = modifier)
        return
    }

    var section by remember { mutableStateOf(AdminSection.ORDERS) }
    var filter by remember { mutableStateOf("ACTIONABLE") }
    var expandedGameId by remember { mutableStateOf<String?>(null) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var editableStoreName by remember(storeName) { mutableStateOf(storeName) }
    var payHolder by remember(paymentConfig.accountHolder) { mutableStateOf(paymentConfig.accountHolder) }
    var payBank by remember(paymentConfig.bankAccountInfo) { mutableStateOf(paymentConfig.bankAccountInfo) }
    var payEwallet by remember(paymentConfig.ewalletNumber) { mutableStateOf(paymentConfig.ewalletNumber) }
    var newAdminPass by remember { mutableStateOf("") }
    var proofTargetOrder by remember { mutableStateOf<OrderEntity?>(null) }

    val qrisPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadStoreQris(uri)
    }

    val pendingCount = remember(orders) { orders.count { it.status == "PENDING" } }
    val processingCount = remember(orders) { orders.count { it.status == "RECEIVED" } }
    val doneCount = remember(orders) { orders.count { it.status == "SUCCESS" } }
    val revenue = remember(orders) { orders.filter { it.status == "SUCCESS" }.sumOf { it.totalAmount } }

    val filteredOrders = remember(orders, filter) {
        when (filter) {
            "ACTIONABLE" -> orders.filter { it.status == "PENDING" || it.status == "RECEIVED" }
            "ALL" -> orders
            else -> orders.filter { it.status == filter }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricCyanContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Admin Panel",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = storeName,
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan
                            )
                        }
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Keluar admin",
                            tint = CoralAlert
                        )
                    }
                }
            }

            // Admin Sub-Tab Switcher
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminSection.entries.forEach { item ->
                        val selected = section == item
                        FilterChip(
                            selected = selected,
                            onClick = { section = item },
                            label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color(0xFF00252C),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("admin_section_${item.name.lowercase()}")
                        )
                    }
                }
            }

            when (section) {
                AdminSection.ORDERS -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminStatTile("Pending", pendingCount.toString(), AmberGold, AmberGoldContainer, Modifier.weight(1f))
                                AdminStatTile("Diproses", processingCount.toString(), ElectricCyan, ElectricCyanContainer, Modifier.weight(1f))
                                AdminStatTile("Sukses", doneCount.toString(), EmeraldSuccess, EmeraldContainer, Modifier.weight(1f))
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Omzet Transaksi Sukses",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatRupiah(revenue),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(adminFilters) { (key, label) ->
                                val selected = filter == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { filter = key },
                                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberGold,
                                        selectedLabelColor = Color(0xFF2B1B00),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        selectedBorderColor = AmberGold
                                    )
                                )
                            }
                        }
                    }

                    if (filteredOrders.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Antrian kosong",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Pesanan baru dari user akan tampil otomatis di sini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredOrders, key = { it.invoiceCode }) { order ->
                            AdminOrderCard(
                                order = order,
                                onAccept = { onAcceptOrder(order) },
                                onOpenProofDialog = { proofTargetOrder = order },
                                onReject = { onRejectOrder(order.invoiceCode) },
                                onViewDetail = { onOpenInvoice(order) }
                            )
                        }
                    }
                }

                AdminSection.CATALOG -> {
                    item {
                        Button(
                            onClick = { showAddGameDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color(0xFF00252C)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_open_add_game_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Game / Produk Baru", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    items(products, key = { it.id }) { product ->
                        AdminCatalogItemCard(
                            product = product,
                            expanded = expandedGameId == product.id,
                            onToggleExpand = {
                                expandedGameId = if (expandedGameId == product.id) null else product.id
                            },
                            onDeleteGame = { onDeleteGame(product.id, product.name) },
                            onAddNominal = { title, price -> onAddNominal(product.id, title, price) },
                            onUpdateNominal = onUpdateNominal,
                            onDeleteNominal = onDeleteNominal
                        )
                    }
                }

                AdminSection.SETTINGS -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ElectricCyan)
                                    Text("Nama Toko", style = MaterialTheme.typography.titleMedium)
                                }
                                OutlinedTextField(
                                    value = editableStoreName,
                                    onValueChange = { editableStoreName = it },
                                    label = { Text("Ubah nama tampilan toko") },
                                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = ElectricCyan) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_store_name_input")
                                )
                                Button(
                                    onClick = { onUpdateStoreName(editableStoreName) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = Color(0xFF00252C)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_save_store_name_button")
                                ) {
                                    Text("Simpan Nama Toko")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Rekening, E-Wallet & QRIS Toko", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(
                                    value = payHolder,
                                    onValueChange = { payHolder = it },
                                    label = { Text("Atas Nama Rekening") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = payBank,
                                    onValueChange = { payBank = it },
                                    label = { Text("Bank & Nomor Rekening") },
                                    placeholder = { Text("Contoh: BCA 1234567890") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = payEwallet,
                                    onValueChange = { payEwallet = it },
                                    label = { Text("Nomor DANA / OVO / GoPay") },
                                    placeholder = { Text("0812-3456-7890") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onUpdatePaymentConfig(payHolder, payBank, payEwallet) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = Color(0xFF00252C)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Info Rekening")
                                }
                                val existingQris = remember(paymentConfig.qrisImagePath) {
                                    paymentConfig.qrisImagePath?.let { File(it) }?.takeIf { it.exists() }
                                }
                                if (existingQris != null) {
                                    AsyncImage(
                                        model = existingQris,
                                        contentDescription = "QRIS toko tersimpan",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        qrisPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (existingQris != null) "Ganti Gambar QRIS Toko" else "Upload Gambar QRIS Toko", color = ElectricCyan)
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = AmberGold)
                                    Text("Ubah Password Admin", style = MaterialTheme.typography.titleMedium)
                                }
                                OutlinedTextField(
                                    value = newAdminPass,
                                    onValueChange = { newAdminPass = it },
                                    label = { Text("Password baru (min. 4 karakter)") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onUpdateAdminPassword(newAdminPass)
                                        newAdminPass = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberGold,
                                        contentColor = Color(0xFF2B1B00)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Password Admin")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGameDialog) {
        AddGameDialog(
            onDismiss = { showAddGameDialog = false },
            onAdd = { name, pub, cat, mode, nomTitle, nomPrice ->
                onAddGame(name, pub, cat, mode, nomTitle, nomPrice)
                showAddGameDialog = false
            }
        )
    }

    proofTargetOrder?.let { target ->
        ConfirmAndSendProofDialog(
            order = target,
            onDismiss = { proofTargetOrder = null },
            onSubmit = { refCode, note, uri ->
                onConfirmWithProof(target, refCode, note, uri)
                proofTargetOrder = null
            }
        )
    }
}

@Composable
private fun AdminLoginGate(
    onLogin: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(ElectricCyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "Login Admin",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Masuk untuk kelola game, harga, cek bukti bayar, dan proses top-up.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = { Text("Password Admin") },
                    placeholder = { Text("Default: admin123") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    isError = error != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_login_password_input")
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralAlert
                    )
                } else {
                    Text(
                        text = "Password demo bawaan: admin123 (bisa diubah di Pengaturan)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        if (!onLogin(password)) {
                            error = "Password salah. Coba lagi."
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = Color(0xFF00252C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_login_submit_button")
                ) {
                    Text("Masuk Admin Panel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AdminStatTile(
    label: String,
    value: String,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = container,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderEntity,
    onAccept: () -> Unit,
    onOpenProofDialog: () -> Unit,
    onReject: () -> Unit,
    onViewDetail: () -> Unit
) {
    val userProofFile = remember(order.userPaymentProofPath) {
        order.userPaymentProofPath?.let { File(it) }?.takeIf { it.exists() }
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDetail)
            .testTag("admin_order_${order.invoiceCode}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.invoiceCode,
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
                StatusPill(status = order.status)
            }
            Column {
                Text(
                    text = "${order.productName} • ${order.nominalTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ID Tujuan: ${if (!order.zoneId.isNullOrBlank()) "${order.targetAccount} (${order.zoneId})" else order.targetAccount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${order.paymentMethodName} • ${formatDateTime(order.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
            if (userProofFile != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Bukti Bayar dari User:",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess
                    )
                    AsyncImage(
                        model = userProofFile,
                        contentDescription = "Bukti bayar dari pembeli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiah(order.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGold,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onViewDetail) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lihat Invoice", color = ElectricCyan)
                }
            }

            when (order.status) {
                "PENDING" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReject,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Gagal", color = CoralAlert)
                        }
                        Button(
                            onClick = onAccept,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color(0xFF00252C)
                            ),
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("admin_accept_${order.invoiceCode}")
                        ) {
                            Icon(Icons.Rounded.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Proses Order")
                        }
                    }
                }

                "RECEIVED" -> {
                    Button(
                        onClick = onOpenProofDialog,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF042512)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_send_proof_${order.invoiceCode}")
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim Bukti & Sukses")
                    }
                }

                "SUCCESS" -> {
                    order.adminRefCode?.let { ref ->
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Bukti terkirim • SN: $ref",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmAndSendProofDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onSubmit: (refCode: String, note: String, imageUri: Uri?) -> Unit
) {
    var refCode by remember(order.invoiceCode) { mutableStateOf("SN-${order.invoiceCode.takeLast(6)}") }
    var note by remember(order.invoiceCode) {
        mutableStateOf("${order.nominalTitle} sudah masuk ke akun ${order.targetAccount}. Terima kasih!")
    }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, tint = EmeraldSuccess)
                Text("Kirim Bukti Top-Up", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${order.invoiceCode} • ${order.productName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
                OutlinedTextField(
                    value = refCode,
                    onValueChange = { refCode = it },
                    label = { Text("Nomor Referensi / SN") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Pesan Bukti ke Pembeli") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (pickedUri != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = pickedUri,
                            contentDescription = "Pratinjau foto bukti",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        IconButton(
                            onClick = { pickedUri = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .background(Color(0xAA0B0E14), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", tint = Color.White)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lampirkan Foto Bukti (Opsional)", color = ElectricCyan)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(refCode, note, pickedUri) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSuccess,
                    contentColor = Color(0xFF042512)
                )
            ) {
                Text("Kirim & Sukses")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
