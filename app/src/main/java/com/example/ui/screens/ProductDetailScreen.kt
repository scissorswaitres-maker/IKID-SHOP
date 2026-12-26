package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogRepository
import com.example.data.InputMode
import com.example.data.NominalItem
import com.example.data.PaymentGroup
import com.example.data.PaymentMethod
import com.example.data.TopupProduct
import com.example.data.local.SavedAccountEntity
import com.example.ui.CheckoutUiState
import com.example.ui.components.BadgeTag
import com.example.ui.components.ProductCoverArt
import com.example.ui.components.SimulationNoticeCard
import com.example.ui.components.SummaryLine
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.util.formatRupiah

@Composable
fun ProductDetailScreen(
    product: TopupProduct,
    state: CheckoutUiState,
    savedAccounts: List<SavedAccountEntity>,
    onBack: () -> Unit,
    onUserIdChange: (String) -> Unit,
    onZoneIdChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onToggleSaveAccount: (Boolean) -> Unit,
    onApplySavedAccount: (SavedAccountEntity) -> Unit,
    onCheckAccount: () -> Unit,
    onSelectNominal: (NominalItem) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onRemovePromo: () -> Unit,
    onBuyClick: () -> Unit,
    onConfirmOrder: () -> Unit,
    onDismissConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val matchingSaved = remember(savedAccounts, product.id) {
        savedAccounts.filter { it.productId == product.id }
    }
    val groupedPayments = remember {
        CatalogRepository.paymentMethods.groupBy { it.group }
    }
    val nominalRows = remember(product.nominals) {
        product.nominals.chunked(2)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    ProductCoverArt(
                        coverRes = product.coverRes,
                        accentStart = product.accentStart,
                        accentEnd = product.accentEnd,
                        iconKey = product.iconKey,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x990B0E14),
                                        Color(0x330B0E14),
                                        Color(0xFF0B0E14)
                                    )
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(start = 8.dp, top = 8.dp)
                            .background(Color(0x880B0E14), CircleShape)
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BadgeTag(
                                text = product.category.label.uppercase(),
                                backgroundColor = ElectricCyanContainer,
                                contentColor = ElectricCyan
                            )
                            BadgeTag(
                                text = "PROSES INSTAN",
                                backgroundColor = EmeraldContainer,
                                contentColor = EmeraldSuccess
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${product.publisher} • Layanan Resmi 24 Jam",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            // Step 1: Data Akun
            item {
                StepCard(stepNumber = "1", title = "Masukkan Data Akun") {
                    if (matchingSaved.isNotEmpty()) {
                        Text(
                            text = "ID Tersimpan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(matchingSaved, key = { it.id }) { saved ->
                                SuggestionChip(
                                    onClick = { onApplySavedAccount(saved) },
                                    label = {
                                        Text(
                                            text = if (saved.zoneId != null) {
                                                "${saved.userId} (${saved.zoneId})"
                                            } else {
                                                saved.userId
                                            },
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = ElectricCyanContainer,
                                        labelColor = ElectricCyan
                                    ),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    val keyboardType = when (product.inputMode) {
                        InputMode.USER_AND_ZONE, InputMode.USER_ID_ONLY -> KeyboardType.Number
                        InputMode.PHONE_NUMBER -> KeyboardType.Phone
                        InputMode.EMAIL_ONLY -> KeyboardType.Email
                        InputMode.RIOT_ID -> KeyboardType.Text
                    }

                    if (product.inputMode == InputMode.USER_AND_ZONE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.userId,
                                onValueChange = onUserIdChange,
                                label = { Text("User ID / UID") },
                                placeholder = { Text(product.inputHint) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                                shape = RoundedCornerShape(14.dp),
                                colors = kilatFieldColors(),
                                modifier = Modifier
                                    .weight(1.45f)
                                    .testTag("checkout_userid_input")
                            )
                            OutlinedTextField(
                                value = state.zoneId,
                                onValueChange = onZoneIdChange,
                                label = { Text(if (product.id == "genshin") "Server" else "Zone ID") },
                                placeholder = { Text(product.zoneHint.orEmpty()) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (product.id == "genshin") KeyboardType.Text else KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = kilatFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_zoneid_input")
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = state.userId,
                            onValueChange = onUserIdChange,
                            label = { Text(product.inputLabel) },
                            placeholder = { Text(product.inputHint) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                            shape = RoundedCornerShape(14.dp),
                            colors = kilatFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_userid_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = product.helperText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onToggleSaveAccount(!state.saveAccountChecked) }
                        ) {
                            Checkbox(
                                checked = state.saveAccountChecked,
                                onCheckedChange = onToggleSaveAccount,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = ElectricCyan,
                                    checkmarkColor = Color(0xFF00252C)
                                )
                            )
                            Text(
                                text = "Simpan ID ini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        if (product.inputMode == InputMode.USER_AND_ZONE ||
                            product.inputMode == InputMode.USER_ID_ONLY ||
                            product.inputMode == InputMode.RIOT_ID
                        ) {
                            OutlinedButton(
                                onClick = onCheckAccount,
                                enabled = !state.isCheckingAccount,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ElectricCyan),
                                modifier = Modifier.testTag("checkout_verify_id_button")
                            ) {
                                if (state.isCheckingAccount) {
                                    CircularProgressIndicator(
                                        color = ElectricCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Cek ID",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.accountCheckMessage != null) {
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = state.accountCheckMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.validationError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = CoralAlert,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = state.validationError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralAlert
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: Pilih Nominal
            item {
                StepCard(stepNumber = "2", title = "Pilih Nominal Top-Up") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        nominalRows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                row.forEach { item ->
                                    val selected = state.selectedNominal?.id == item.id
                                    val effectivePrice = if (selected) state.selectedNominal?.price ?: item.price else item.price
                                    NominalOptionCard(
                                        item = item.copy(price = effectivePrice),
                                        selected = selected,
                                        onClick = { onSelectNominal(item) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Step 3: Metode Pembayaran
            item {
                StepCard(stepNumber = "3", title = "Pilih Metode Pembayaran") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PaymentGroup.entries.forEach { group ->
                            val methods = groupedPayments[group].orEmpty()
                            if (methods.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = group.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    group.badge?.let { badge ->
                                        BadgeTag(
                                            text = badge,
                                            backgroundColor = if (badge == "TERMURAH") EmeraldContainer else ElectricCyanContainer,
                                            contentColor = if (badge == "TERMURAH") EmeraldSuccess else ElectricCyan
                                        )
                                    }
                                }
                                methods.forEach { method ->
                                    val selected = state.selectedPayment.id == method.id
                                    val fee = method.calculateFee(state.subtotal)
                                    PaymentMethodRow(
                                        method = method,
                                        fee = fee,
                                        totalWithFee = state.subtotal + fee - state.discount,
                                        selected = selected,
                                        onClick = { onSelectPayment(method) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 4: Promo & Kontak
            item {
                StepCard(stepNumber = "4", title = "Kode Promo & Bukti Transaksi") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.promoInput,
                            onValueChange = onPromoInputChange,
                            placeholder = { Text("Contoh: KILAT10") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = AmberGold
                                )
                            },
                            trailingIcon = {
                                if (state.appliedPromo != null) {
                                    IconButton(onClick = onRemovePromo) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus promo",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = kilatFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_promo_input")
                        )
                        Button(
                            onClick = onApplyPromo,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = Color(0xFF2B1B00)
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("checkout_apply_promo_button")
                        ) {
                            Text("Pakai", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    AnimatedVisibility(visible = state.promoFeedback != null) {
                        Text(
                            text = state.promoFeedback.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.promoIsError) CoralAlert else EmeraldSuccess,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CatalogRepository.promoCodes, key = { it.code }) { promo ->
                            SuggestionChip(
                                onClick = {
                                    onPromoInputChange(promo.code)
                                },
                                label = {
                                    Text(
                                        text = "${promo.code} • ${promo.badge}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = AmberGoldContainer,
                                    labelColor = AmberGold
                                ),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = state.contactInfo,
                        onValueChange = onContactChange,
                        label = { Text("No. WhatsApp / Email (Opsional)") },
                        placeholder = { Text("Untuk kirim salinan bukti bayar") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kilatFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_contact_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryLine("Harga Produk", formatRupiah(state.subtotal))
                    SummaryLine(
                        "Biaya Layanan",
                        if (state.fee == 0) "Gratis" else formatRupiah(state.fee),
                        valueColor = if (state.fee == 0) EmeraldSuccess else MaterialTheme.colorScheme.onBackground
                    )
                    if (state.discount > 0) {
                        SummaryLine(
                            "Diskon (${state.appliedPromo?.code})",
                            "- ${formatRupiah(state.discount)}",
                            valueColor = EmeraldSuccess
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    SummaryLine(
                        "Total Bayar",
                        formatRupiah(state.total),
                        valueColor = ElectricCyan,
                        isBold = true
                    )
                }
            }

            item {
                SimulationNoticeCard(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // Sticky bottom checkout bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Pembayaran",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatRupiah(state.total),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onBuyClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = Color(0xFF00252C)
                    ),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("checkout_buy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Beli Sekarang", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (state.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissConfirm,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                    Text("Konfirmasi Pesanan", style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SummaryLine("Produk", product.name)
                    SummaryLine("Item", state.selectedNominal?.title.orEmpty())
                    SummaryLine(
                        "Tujuan",
                        if (state.zoneId.isNotBlank()) "${state.userId} (${state.zoneId})" else state.userId
                    )
                    state.accountNickname?.let { SummaryLine("Nickname", it, valueColor = EmeraldSuccess) }
                    SummaryLine("Metode", state.selectedPayment.name)
                    if (state.discount > 0) {
                        SummaryLine("Diskon", "- ${formatRupiah(state.discount)}", valueColor = EmeraldSuccess)
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    SummaryLine("Total Bayar", formatRupiah(state.total), valueColor = ElectricCyan, isBold = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pesanan dibuat dalam mode simulasi demo tanpa memotong saldo asli.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmOrder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = Color(0xFF00252C)
                    ),
                    modifier = Modifier.testTag("confirm_order_button")
                ) {
                    Text("Buat Invoice")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissConfirm) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun StepCard(
    stepNumber: String,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ElectricCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF00252C)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun NominalOptionCard(
    item: NominalItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) ElectricCyanContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ElectricCyan else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("nominal_option_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            item.tag?.let { tag ->
                BadgeTag(
                    text = tag,
                    backgroundColor = if (selected) ElectricCyan else AmberGoldContainer,
                    contentColor = if (selected) Color(0xFF00252C) else AmberGold
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            item.subtitle?.let { sub ->
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatRupiah(item.price),
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) ElectricCyan else AmberGold,
                fontWeight = FontWeight.Bold
            )
            item.originalPrice?.let { orig ->
                Text(
                    text = formatRupiah(orig),
                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodRow(
    method: PaymentMethod,
    fee: Int,
    totalWithFee: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) ElectricCyanContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ElectricCyan else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("payment_method_${method.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(method.accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = method.name.take(2).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = method.accentColor
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = method.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    method.promoTag?.let { tag ->
                        BadgeTag(
                            text = tag,
                            backgroundColor = EmeraldContainer,
                            contentColor = EmeraldSuccess
                        )
                    }
                }
                Text(
                    text = method.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupiah(maxOf(0, totalWithFee)),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (fee == 0) "Gratis admin" else "+${formatRupiah(fee)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (fee == 0) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun kilatFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
)
