package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.OrderEntity
import com.example.ui.components.SimulatedQrCode
import com.example.ui.components.SimulationNoticeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SummaryLine
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.util.formatCountdown
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import java.io.File
import kotlinx.coroutines.delay

@Composable
fun InvoiceScreen(
    order: OrderEntity?,
    paymentConfig: com.example.ui.StorePaymentConfig,
    onBack: () -> Unit,
    onUploadUserProof: (OrderEntity, Uri) -> Unit,
    onSimulateSuccess: (OrderEntity) -> Unit,
    onSimulateExpired: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onBuyAgain: (OrderEntity) -> Unit,
    onGoHistory: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    val userProofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && order != null) {
            onUploadUserProof(order, uri)
        }
    }

    var remainingSeconds by remember(order?.invoiceCode, order?.status) {
        val left = if (order != null) {
            maxOf(0L, (order.expiresAtMillis - System.currentTimeMillis()) / 1000L)
        } else 0L
        mutableLongStateOf(left)
    }

    LaunchedEffect(order?.invoiceCode, order?.status) {
        if (order != null && order.status == "PENDING") {
            while (remainingSeconds > 0L) {
                delay(1000L)
                remainingSeconds = maxOf(0L, (order.expiresAtMillis - System.currentTimeMillis()) / 1000L)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("invoice_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Status & Detail Pesanan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (order == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Pesanan tidak ditemukan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        val (h, m, s) = formatCountdown(remainingSeconds)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Hero Card
            item {
                val (bg, accent, title, sub) = when (order.status) {
                    "SUCCESS" -> InvoiceStatusVisual(
                        bg = EmeraldContainer,
                        accent = EmeraldSuccess,
                        title = "Top-Up Sukses!",
                        sub = "Admin telah mengonfirmasi pesanan dan mengirim bukti di bawah ini."
                    )
                    "RECEIVED" -> InvoiceStatusVisual(
                        bg = ElectricCyanContainer,
                        accent = ElectricCyan,
                        title = "Pesanan Diproses",
                        sub = "Admin sedang memproses top-up ke akun tujuan. Bukti muncul saat status Sukses."
                    )
                    "EXPIRED" -> InvoiceStatusVisual(
                        bg = CoralContainer,
                        accent = CoralAlert,
                        title = "Pesanan Gagal",
                        sub = "Batas waktu berakhir atau ditolak admin. Kamu bisa buat pesanan baru."
                    )
                    else -> InvoiceStatusVisual(
                        bg = AmberGoldContainer,
                        accent = AmberGold,
                        title = "Pending — Menunggu Bayar",
                        sub = "Bayar & upload bukti sebelum waktu habis ($h:$m:$s)."
                    )
                }

                Surface(
                    color = bg,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(accent.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (order.status) {
                                    "SUCCESS" -> Icons.Rounded.CheckCircle
                                    "RECEIVED" -> Icons.Rounded.HourglassTop
                                    "EXPIRED" -> Icons.Rounded.WarningAmber
                                    else -> Icons.Rounded.Schedule
                                },
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StatusPill(status = order.status)
                    }
                }
            }

            // Order Progress Timeline
            if (order.status != "EXPIRED") {
                item {
                    OrderTimelineCard(status = order.status)
                }
            }

            // Admin Proof Card when SUCCESS
            if (order.status == "SUCCESS" && (!order.adminRefCode.isNullOrBlank() || !order.adminProofNote.isNullOrBlank() || !order.adminProofImagePath.isNullOrBlank())) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Bukti Pengiriman dari Admin",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSuccess
                                )
                            }

                            order.adminRefCode?.let { ref ->
                                Surface(
                                    color = EmeraldContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "Nomor Referensi / SN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess
                                            )
                                            Text(
                                                text = ref,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(ref))
                                                onCopyFeedback("Nomor referensi disalin")
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy),
                                                tint = EmeraldSuccess
                                            )
                                        }
                                    }
                                }
                            }

                            order.adminProofNote?.let { note ->
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            order.adminProofImagePath?.let { path ->
                                val file = remember(path) { File(path) }
                                if (file.exists()) {
                                    AsyncImage(
                                        model = file,
                                        contentDescription = stringResource(R.string.cd_proof_image),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Voucher code reveal if digital voucher paid
            if (order.status == "SUCCESS" && !order.voucherCode.isNullOrBlank()) {
                item {
                    Surface(
                        color = ElectricCyanContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kode Voucher Digital (Demo)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = order.voucherCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(order.voucherCode))
                                    onCopyFeedback("Kode voucher disalin")
                                },
                                modifier = Modifier.testTag("copy_voucher_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy),
                                    tint = ElectricCyan
                                )
                            }
                        }
                    }
                }
            }

            // Payment instruction card (when PENDING)
            if (order.status == "PENDING") {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = order.paymentMethodName,
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (order.paymentGroup == "QRIS") {
                                val qrisFile = remember(paymentConfig.qrisImagePath) {
                                    paymentConfig.qrisImagePath?.let { File(it) }?.takeIf { it.exists() }
                                }
                                if (qrisFile != null) {
                                    AsyncImage(
                                        model = qrisFile,
                                        contentDescription = stringResource(R.string.cd_qris),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(200.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                } else {
                                    SimulatedQrCode(
                                        seedText = order.invoiceCode + order.totalAmount,
                                        contentDescriptionText = stringResource(R.string.cd_qris),
                                        qrSize = 186.dp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "a.n. ${paymentConfig.accountHolder}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Scan QRIS di atas dengan e-wallet atau m-banking",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = if (order.paymentGroup == "EWALLET") {
                                        "Transfer E-Wallet (${paymentConfig.accountHolder})"
                                    } else {
                                        "Transfer Rekening / VA (${paymentConfig.accountHolder})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val targetNumber = if (order.paymentGroup == "EWALLET") {
                                    paymentConfig.ewalletNumber
                                } else {
                                    paymentConfig.bankAccountInfo
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = targetNumber,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ElectricCyan
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(targetNumber))
                                                onCopyFeedback("Nomor tujuan disalin")
                                            },
                                            modifier = Modifier.testTag("copy_payment_code_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy),
                                                tint = ElectricCyan
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kode Pesanan / Referensi: ${order.paymentCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            // User Upload Bukti Bayar section
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Upload Bukti Pembayaran",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val userFile = remember(order.userPaymentProofPath) {
                                        order.userPaymentProofPath?.let { File(it) }?.takeIf { it.exists() }
                                    }
                                    if (userFile != null) {
                                        AsyncImage(
                                            model = userFile,
                                            contentDescription = "Bukti bayar dari pembeli",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Text(
                                            text = "Bukti bayar terkirim — menunggu pengecekan admin",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldSuccess,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            userProofPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ElectricCyan,
                                            contentColor = Color(0xFF00252C)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("upload_user_payment_proof_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.UploadFile,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (userFile != null) "Ganti Bukti Bayar" else "Upload Bukti Bayar")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onOpenAdmin,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("invoice_open_admin_button")
                            ) {
                                Text("Cek di Admin Panel", color = ElectricCyan)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onSimulateSuccess(order) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("simulate_pay_success_button")
                            ) {
                                Text("Konfirmasi Cepat (Simulasi)", color = EmeraldSuccess)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onSimulateExpired(order.invoiceCode) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("simulate_pay_expire_button")
                            ) {
                                Text("Tandai Gagal", color = CoralAlert)
                            }
                        }
                    }
                }
            }

            if (order.status == "RECEIVED") {
                item {
                    Button(
                        onClick = onOpenAdmin,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF00252C)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Kirim Bukti di Panel Admin", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Invoice details card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Nomor Invoice",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.invoiceCode,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricCyan
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(order.invoiceCode))
                                    onCopyFeedback("Nomor invoice disalin")
                                },
                                modifier = Modifier.testTag("copy_invoice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy),
                                    tint = ElectricCyan
                                )
                            }
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        SummaryLine("Produk", order.productName)
                        SummaryLine("Nominal", order.nominalTitle)
                        SummaryLine(
                            "Tujuan",
                            if (!order.zoneId.isNullOrBlank()) "${order.targetAccount} (${order.zoneId})" else order.targetAccount
                        )
                        SummaryLine("Metode Bayar", order.paymentMethodName)
                        SummaryLine("Waktu Order", formatDateTime(order.createdAtMillis))
                        order.receivedAtMillis?.let {
                            SummaryLine("Diterima Admin", formatDateTime(it), valueColor = ElectricCyan)
                        }
                        order.paidAtMillis?.let {
                            SummaryLine("Terkonfirmasi", formatDateTime(it), valueColor = EmeraldSuccess)
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        SummaryLine("Subtotal", formatRupiah(order.subtotal))
                        SummaryLine(
                            "Biaya Layanan",
                            if (order.fee == 0) "Gratis" else formatRupiah(order.fee),
                            valueColor = if (order.fee == 0) EmeraldSuccess else MaterialTheme.colorScheme.onBackground
                        )
                        if (order.discount > 0) {
                            SummaryLine(
                                "Diskon (${order.promoCode})",
                                "- ${formatRupiah(order.discount)}",
                                valueColor = EmeraldSuccess
                            )
                        }
                        SummaryLine(
                            "Total Pembayaran",
                            formatRupiah(order.totalAmount),
                            valueColor = ElectricCyan,
                            isBold = true
                        )
                    }
                }
            }

            item { SimulationNoticeCard() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onGoHistory,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Lihat Pesanan", color = MaterialTheme.colorScheme.onBackground)
                    }
                    Button(
                        onClick = { onBuyAgain(order) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF00252C)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("invoice_buy_again_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Beli Lagi")
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTimelineCard(status: String) {
    val stepIndex = when (status) {
        "PENDING" -> 0
        "RECEIVED" -> 1
        "SUCCESS" -> 2
        else -> 0
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimelineNode("Dibuat", active = stepIndex >= 0, modifier = Modifier.weight(1f))
            HorizontalDivider(
                color = if (stepIndex >= 1) ElectricCyan else MaterialTheme.colorScheme.outlineVariant,
                thickness = 2.dp,
                modifier = Modifier.width(24.dp)
            )
            TimelineNode("Diterima", active = stepIndex >= 1, modifier = Modifier.weight(1f))
            HorizontalDivider(
                color = if (stepIndex >= 2) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant,
                thickness = 2.dp,
                modifier = Modifier.width(24.dp)
            )
            TimelineNode("Terkirim", active = stepIndex >= 2, doneColor = EmeraldSuccess, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TimelineNode(
    label: String,
    active: Boolean,
    doneColor: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (active) doneColor else MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            if (active) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF00252C),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) doneColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class InvoiceStatusVisual(
    val bg: Color,
    val accent: Color,
    val title: String,
    val sub: String
)
