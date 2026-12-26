package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

object CatalogRepository {

    val promoCodes: List<PromoCode> = listOf(
        PromoCode(
            code = "KILAT10",
            title = "Diskon Kilat 10%",
            description = "Potongan 10% hingga Rp 15.000 untuk semua game & voucher.",
            minSpend = 15_000,
            discountPercent = 10,
            maxDiscount = 15_000,
            validUntil = "31 Des 2026",
            badge = "POPULER"
        ),
        PromoCode(
            code = "GAMER5",
            title = "Cashback Instan Rp 5.000",
            description = "Potongan langsung Rp 5.000 minimal transaksi Rp 30.000.",
            minSpend = 30_000,
            flatDiscount = 5_000,
            validUntil = "31 Des 2026",
            badge = "HEMAT"
        ),
        PromoCode(
            code = "NEWUSER",
            title = "Spesial Pengguna Baru",
            description = "Potongan langsung Rp 10.000 minimal belanja Rp 50.000.",
            minSpend = 50_000,
            flatDiscount = 10_000,
            validUntil = "15 Jan 2027",
            badge = "BARU"
        )
    )

    val paymentMethods: List<PaymentMethod> = listOf(
        PaymentMethod(
            id = "qris",
            name = "QRIS Instant",
            subtitle = "Scan pakai BCA, Mandiri, GoPay, DANA, OVO",
            group = PaymentGroup.QRIS,
            feeFlat = 0,
            promoTag = "BEBAS BIAYA",
            accentColor = Color(0xFF00E5FF)
        ),
        PaymentMethod(
            id = "dana",
            name = "DANA",
            subtitle = "Bayar otomatis lewat aplikasi DANA",
            group = PaymentGroup.EWALLET,
            feeFlat = 500,
            accentColor = Color(0xFF108EE9)
        ),
        PaymentMethod(
            id = "gopay",
            name = "GoPay",
            subtitle = "Proses instan 1 detik via GoPay",
            group = PaymentGroup.EWALLET,
            feeFlat = 750,
            accentColor = Color(0xFF00AA13)
        ),
        PaymentMethod(
            id = "ovo",
            name = "OVO",
            subtitle = "Kirim notifikasi pembayaran ke nomor OVO",
            group = PaymentGroup.EWALLET,
            feeFlat = 750,
            accentColor = Color(0xFF7B3FE4)
        ),
        PaymentMethod(
            id = "shopeepay",
            name = "ShopeePay",
            subtitle = "Bisa pakai saldo & koin ShopeePay",
            group = PaymentGroup.EWALLET,
            feeFlat = 600,
            accentColor = Color(0xFFEE4D2D)
        ),
        PaymentMethod(
            id = "bca_va",
            name = "BCA Virtual Account",
            subtitle = "Dicek otomatis via m-BCA / KlikBCA",
            group = PaymentGroup.VIRTUAL_ACCOUNT,
            feeFlat = 1_500,
            accentColor = Color(0xFF005FAF)
        ),
        PaymentMethod(
            id = "mandiri_va",
            name = "Mandiri Virtual Account",
            subtitle = "Dicek otomatis via Livin' by Mandiri",
            group = PaymentGroup.VIRTUAL_ACCOUNT,
            feeFlat = 1_500,
            accentColor = Color(0xFFFFB020)
        ),
        PaymentMethod(
            id = "bri_va",
            name = "BRI Virtual Account",
            subtitle = "Dicek otomatis via BRImo & ATM BRI",
            group = PaymentGroup.VIRTUAL_ACCOUNT,
            feeFlat = 1_500,
            accentColor = Color(0xFF00529C)
        ),
        PaymentMethod(
            id = "bni_va",
            name = "BNI Virtual Account",
            subtitle = "Dicek otomatis via Wondr / BNI Mobile",
            group = PaymentGroup.VIRTUAL_ACCOUNT,
            feeFlat = 1_500,
            accentColor = Color(0xFFF15A22)
        ),
        PaymentMethod(
            id = "alfamart",
            name = "Alfamart / Alfamidi",
            subtitle = "Tunjukkan kode bayar ke kasir terdekat",
            group = PaymentGroup.RETAIL,
            feeFlat = 2_500,
            accentColor = Color(0xFFE11D48)
        ),
        PaymentMethod(
            id = "indomaret",
            name = "Indomaret",
            subtitle = "Bayar tunai atau debit di kasir Indomaret",
            group = PaymentGroup.RETAIL,
            feeFlat = 2_500,
            accentColor = Color(0xFF2563EB)
        )
    )

    val products: List<TopupProduct> = listOf(
        TopupProduct(
            id = "mlbb",
            name = "Mobile Legends",
            publisher = "Moonton",
            category = ProductCategory.GAME_MOBILE,
            inputMode = InputMode.USER_AND_ZONE,
            inputLabel = "User ID & Zone ID",
            inputHint = "123456789",
            zoneHint = "1234",
            helperText = "Buka profil di dalam game, lalu masukkan User ID dan Zone ID (angka di dalam kurung).",
            badge = "HOT",
            isPopular = true,
            coverRes = R.drawable.img_game_moba,
            accentStart = Color(0xFF0EA5E9),
            accentEnd = Color(0xFF1D4ED8),
            iconKey = "moba",
            nominals = listOf(
                NominalItem("ml_wdp", "Weekly Diamond Pass", "Bonus 220 Diamonds + 70 COA", "Membership", 27_500, 32_000, "TERLARIS"),
                NominalItem("ml_twilight", "Twilight Pass", "Skin Miya & reward eksklusif", "Membership", 148_000, 165_000, "HEMAT"),
                NominalItem("ml_86", "86 Diamonds", "78 + 8 Bonus", "Diamonds", 19_500, 22_000),
                NominalItem("ml_172", "172 Diamonds", "156 + 16 Bonus", "Diamonds", 38_500, 44_000),
                NominalItem("ml_257", "257 Diamonds", "234 + 23 Bonus", "Diamonds", 57_000, 65_000, "POPULER"),
                NominalItem("ml_344", "344 Diamonds", "312 + 32 Bonus", "Diamonds", 76_000, 86_000),
                NominalItem("ml_514", "514 Diamonds", "468 + 46 Bonus", "Diamonds", 113_000, 128_000),
                NominalItem("ml_706", "706 Diamonds", "625 + 81 Bonus", "Diamonds", 154_000, 175_000, "BEST VALUE")
            )
        ),
        TopupProduct(
            id = "ff",
            name = "Free Fire",
            publisher = "Garena",
            category = ProductCategory.GAME_MOBILE,
            inputMode = InputMode.USER_ID_ONLY,
            inputLabel = "Player ID",
            inputHint = "Contoh: 294810293",
            helperText = "Temukan Player ID kamu di bawah nama profil pada lobby Free Fire.",
            badge = "PROMO",
            isPopular = true,
            coverRes = R.drawable.img_game_battle,
            accentStart = Color(0xFFF59E0B),
            accentEnd = Color(0xFFDC2626),
            iconKey = "battle",
            nominals = listOf(
                NominalItem("ff_mm", "Membership Mingguan", "450 Diamonds total", "Membership", 28_500, 33_000, "TERLARIS"),
                NominalItem("ff_mb", "Membership Bulanan", "2.600 Diamonds total", "Membership", 85_000, 99_000, "BEST VALUE"),
                NominalItem("ff_70", "70 Diamonds", "Proses 1 detik", "Diamonds", 9_500, 11_000),
                NominalItem("ff_140", "140 Diamonds", "Bonus poin event", "Diamonds", 18_500, 21_500),
                NominalItem("ff_355", "355 Diamonds", "355 + Bonus misi", "Diamonds", 46_000, 52_000, "POPULER"),
                NominalItem("ff_720", "720 Diamonds", "Cocok untuk Elite Pass", "Diamonds", 92_000, 105_000),
                NominalItem("ff_1450", "1.450 Diamonds", "Bonus 50 Diamonds", "Diamonds", 184_000, 210_000)
            )
        ),
        TopupProduct(
            id = "genshin",
            name = "Genshin Impact",
            publisher = "HoYoverse",
            category = ProductCategory.GAME_MOBILE,
            inputMode = InputMode.USER_AND_ZONE,
            inputLabel = "UID & Server",
            inputHint = "800123456",
            zoneHint = "Asia",
            helperText = "Masukkan UID 9 digit dan nama server (Asia / America / Europe / TW-HK-MO).",
            badge = "POPULER",
            isPopular = true,
            coverRes = R.drawable.img_game_rpg,
            accentStart = Color(0xFF38BDF8),
            accentEnd = Color(0xFF6366F1),
            iconKey = "rpg",
            nominals = listOf(
                NominalItem("gi_welkin", "Blessing of Welkin Moon", "300 GC + 2.700 Primogem", "Pass", 63_000, 79_000, "TERLARIS"),
                NominalItem("gi_60", "60 Genesis Crystals", "Bonus top-up pertama 2x", "Crystals", 14_000, 16_000),
                NominalItem("gi_300", "300+30 Genesis Crystals", "Total 330 Crystals", "Crystals", 65_000, 79_000),
                NominalItem("gi_980", "980+110 Genesis Crystals", "Total 1.090 Crystals", "Crystals", 198_000, 249_000, "POPULER"),
                NominalItem("gi_1980", "1.980+260 Genesis Crystals", "Total 2.240 Crystals", "Crystals", 398_000, 479_000)
            )
        ),
        TopupProduct(
            id = "pubgm",
            name = "PUBG Mobile",
            publisher = "Level Infinite",
            category = ProductCategory.GAME_MOBILE,
            inputMode = InputMode.USER_ID_ONLY,
            inputLabel = "Character ID",
            inputHint = "Contoh: 5123456789",
            helperText = "Salin Character ID dari menu profil kiri atas di lobby PUBG Mobile.",
            isPopular = true,
            accentStart = Color(0xFFFBBF24),
            accentEnd = Color(0xFF78350F),
            iconKey = "shooter",
            nominals = listOf(
                NominalItem("pubg_60", "60 UC", "Server Global / ID", "UC", 14_500, 16_000),
                NominalItem("pubg_325", "325 UC", "300 + 25 Bonus", "UC", 71_000, 79_000, "POPULER"),
                NominalItem("pubg_660", "660 UC", "600 + 60 Bonus", "UC", 142_000, 159_000, "TERLARIS"),
                NominalItem("pubg_1800", "1.800 UC", "1.500 + 300 Bonus", "UC", 352_000, 399_000)
            )
        ),
        TopupProduct(
            id = "hok",
            name = "Honor of Kings",
            publisher = "Level Infinite",
            category = ProductCategory.GAME_MOBILE,
            inputMode = InputMode.USER_ID_ONLY,
            inputLabel = "Player ID (UID)",
            inputHint = "Contoh: 1092837465",
            helperText = "Cek UID di halaman pengaturan akun atau profil dalam game.",
            badge = "BARU",
            accentStart = Color(0xFF14B8A6),
            accentEnd = Color(0xFF0F766E),
            iconKey = "sword",
            nominals = listOf(
                NominalItem("hok_weekly", "Weekly Card", "Token harian + voucher skin", "Pass", 16_000, 19_000, "HEMAT"),
                NominalItem("hok_80", "80 Tokens", "Instan masuk akun", "Tokens", 14_500),
                NominalItem("hok_240", "240 Tokens", "Bonus poin VIP", "Tokens", 43_000, 49_000, "POPULER"),
                NominalItem("hok_560", "560 Tokens", "Cocok untuk skin Epic", "Tokens", 99_000, 115_000)
            )
        ),
        TopupProduct(
            id = "valorant",
            name = "Valorant",
            publisher = "Riot Games",
            category = ProductCategory.GAME_PC,
            inputMode = InputMode.RIOT_ID,
            inputLabel = "Riot ID",
            inputHint = "Contoh: KilatPlayer#ID1",
            helperText = "Gunakan format Username#Tagline sesuai akun Riot server Indonesia/APAC.",
            badge = "PC",
            isPopular = true,
            accentStart = Color(0xFFF43F5E),
            accentEnd = Color(0xFF881337),
            iconKey = "fps",
            nominals = listOf(
                NominalItem("val_475", "475 VP", "Region Indonesia", "Points", 52_000, 56_000),
                NominalItem("val_1000", "1.000 VP", "Cocok untuk Battle Pass", "Points", 104_000, 112_000, "TERLARIS"),
                NominalItem("val_2050", "2.050 VP", "1.900 + 150 Bonus", "Points", 206_000, 224_000, "POPULER"),
                NominalItem("val_3650", "3.650 VP", "3.300 + 350 Bonus", "Points", 362_000, 389_000)
            )
        ),
        TopupProduct(
            id = "roblox",
            name = "Roblox Gift Card",
            publisher = "Roblox Corp.",
            category = ProductCategory.VOUCHER,
            inputMode = InputMode.EMAIL_ONLY,
            inputLabel = "Email Penerima Kode",
            inputHint = "nama@email.com",
            helperText = "Kode voucher digital akan ditampilkan di halaman invoice dan ringkasan pesanan.",
            isPopular = true,
            accentStart = Color(0xFF64748B),
            accentEnd = Color(0xFF1E293B),
            iconKey = "cube",
            nominals = listOf(
                NominalItem("rbx_100", "Gift Card Rp 100.000", "± 800 Robux", "Voucher", 96_500, 100_000, "POPULER"),
                NominalItem("rbx_200", "Gift Card Rp 200.000", "± 1.700 Robux", "Voucher", 192_000, 200_000),
                NominalItem("rbx_300", "Gift Card Rp 300.000", "± 2.600 Robux", "Voucher", 287_000, 300_000, "HEMAT")
            )
        ),
        TopupProduct(
            id = "steam",
            name = "Steam Wallet IDR",
            publisher = "Valve",
            category = ProductCategory.GAME_PC,
            inputMode = InputMode.EMAIL_ONLY,
            inputLabel = "Email Penerima Kode",
            inputHint = "nama@email.com",
            helperText = "Kode Steam Wallet region Indonesia dikirim instan setelah pembayaran dikonfirmasi.",
            accentStart = Color(0xFF3B82F6),
            accentEnd = Color(0xFF0F172A),
            iconKey = "steam",
            nominals = listOf(
                NominalItem("stm_12", "IDR 12.000", "Kode Region ID", "Wallet", 12_800),
                NominalItem("stm_45", "IDR 45.000", "Kode Region ID", "Wallet", 46_500, 49_000),
                NominalItem("stm_90", "IDR 90.000", "Kode Region ID", "Wallet", 91_500, 96_000, "POPULER"),
                NominalItem("stm_250", "IDR 250.000", "Kode Region ID", "Wallet", 252_000, 265_000)
            )
        ),
        TopupProduct(
            id = "gplay",
            name = "Google Play",
            publisher = "Google",
            category = ProductCategory.VOUCHER,
            inputMode = InputMode.EMAIL_ONLY,
            inputLabel = "Email Penerima Kode",
            inputHint = "nama@email.com",
            helperText = "Tukarkan kode voucher di Play Store akun Indonesia.",
            accentStart = Color(0xFF22C55E),
            accentEnd = Color(0xFF0EA5E9),
            iconKey = "play",
            nominals = listOf(
                NominalItem("gp_20", "Voucher Rp 20.000", "Region Indonesia", "Voucher", 21_000),
                NominalItem("gp_50", "Voucher Rp 50.000", "Region Indonesia", "Voucher", 51_500, 54_000, "POPULER"),
                NominalItem("gp_100", "Voucher Rp 100.000", "Region Indonesia", "Voucher", 101_000, 106_000)
            )
        ),
        TopupProduct(
            id = "dana_saldo",
            name = "Saldo DANA",
            publisher = "Dompet Digital",
            category = ProductCategory.WALLET_PULSA,
            inputMode = InputMode.PHONE_NUMBER,
            inputLabel = "Nomor HP DANA",
            inputHint = "081234567890",
            helperText = "Pastikan nomor HP sudah terdaftar di aplikasi DANA dan aktif.",
            badge = "INSTAN",
            accentStart = Color(0xFF0284C7),
            accentEnd = Color(0xFF0369A1),
            iconKey = "wallet",
            nominals = listOf(
                NominalItem("dn_25", "DANA Rp 25.000", "Biaya admin ringan", "Saldo", 25_800),
                NominalItem("dn_50", "DANA Rp 50.000", "Proses otomatis", "Saldo", 50_800, 52_000, "POPULER"),
                NominalItem("dn_100", "DANA Rp 100.000", "Proses otomatis", "Saldo", 100_900, 102_500),
                NominalItem("dn_200", "DANA Rp 200.000", "Limit tinggi", "Saldo", 201_000)
            )
        ),
        TopupProduct(
            id = "pulsa_tsel",
            name = "Pulsa Telkomsel",
            publisher = "Operator Seluler",
            category = ProductCategory.WALLET_PULSA,
            inputMode = InputMode.PHONE_NUMBER,
            inputLabel = "Nomor Telkomsel",
            inputHint = "081234567890",
            helperText = "Berlaku untuk kartu prabayar SimPATI, AS, Loop, dan by.U.",
            accentStart = Color(0xFFEF4444),
            accentEnd = Color(0xFF991B1B),
            iconKey = "pulsa",
            nominals = listOf(
                NominalItem("tsel_10", "Pulsa Rp 10.000", "Masa aktif +15 hari", "Pulsa", 10_800),
                NominalItem("tsel_25", "Pulsa Rp 25.000", "Masa aktif +30 hari", "Pulsa", 25_500),
                NominalItem("tsel_50", "Pulsa Rp 50.000", "Masa aktif +45 hari", "Pulsa", 49_800, 51_500, "HEMAT"),
                NominalItem("tsel_100", "Pulsa Rp 100.000", "Masa aktif +60 hari", "Pulsa", 98_500, 102_000, "POPULER")
            )
        ),
        TopupProduct(
            id = "gopay_saldo",
            name = "Saldo GoPay",
            publisher = "Dompet Digital",
            category = ProductCategory.WALLET_PULSA,
            inputMode = InputMode.PHONE_NUMBER,
            inputLabel = "Nomor HP GoPay",
            inputHint = "081234567890",
            helperText = "Isi saldo GoPay pelanggan langsung masuk tanpa antri.",
            accentStart = Color(0xFF10B981),
            accentEnd = Color(0xFF047857),
            iconKey = "wallet_green",
            nominals = listOf(
                NominalItem("gpy_25", "GoPay Rp 25.000", "Instan masuk saldo", "Saldo", 26_000),
                NominalItem("gpy_50", "GoPay Rp 50.000", "Instan masuk saldo", "Saldo", 51_000, 52_500, "POPULER"),
                NominalItem("gpy_100", "GoPay Rp 100.000", "Instan masuk saldo", "Saldo", 101_200)
            )
        )
    )

    val flashSales: List<FlashSaleItem> = listOf(
        FlashSaleItem(
            id = "fs_ml_wdp",
            productId = "mlbb",
            productName = "Mobile Legends",
            nominal = NominalItem("ml_wdp", "Weekly Diamond Pass", "Bonus 220 DM", "Membership", 25_900, 32_000, "FLASH"),
            soldPercent = 0.82f,
            remainingStock = 18,
            coverRes = R.drawable.img_game_moba,
            accentStart = Color(0xFF0EA5E9),
            accentEnd = Color(0xFF1D4ED8),
            iconKey = "moba"
        ),
        FlashSaleItem(
            id = "fs_ff_140",
            productId = "ff",
            productName = "Free Fire",
            nominal = NominalItem("ff_140", "140 Diamonds", "Bonus poin event", "Diamonds", 16_900, 21_500, "FLASH"),
            soldPercent = 0.69f,
            remainingStock = 31,
            coverRes = R.drawable.img_game_battle,
            accentStart = Color(0xFFF59E0B),
            accentEnd = Color(0xFFDC2626),
            iconKey = "battle"
        ),
        FlashSaleItem(
            id = "fs_gi_welkin",
            productId = "genshin",
            productName = "Genshin Impact",
            nominal = NominalItem("gi_welkin", "Welkin Moon", "300 GC + 2.700 PG", "Pass", 58_900, 79_000, "FLASH"),
            soldPercent = 0.76f,
            remainingStock = 12,
            coverRes = R.drawable.img_game_rpg,
            accentStart = Color(0xFF38BDF8),
            accentEnd = Color(0xFF6366F1),
            iconKey = "rpg"
        ),
        FlashSaleItem(
            id = "fs_val_1000",
            productId = "valorant",
            productName = "Valorant",
            nominal = NominalItem("val_1000", "1.000 VP", "Region Indonesia", "Points", 98_500, 112_000, "FLASH"),
            soldPercent = 0.54f,
            remainingStock = 23,
            coverRes = null,
            accentStart = Color(0xFFF43F5E),
            accentEnd = Color(0xFF881337),
            iconKey = "fps"
        )
    )

    fun findProduct(id: String): TopupProduct? = products.firstOrNull { it.id == id }

    fun findPaymentMethod(id: String): PaymentMethod =
        paymentMethods.firstOrNull { it.id == id } ?: paymentMethods.first()

    fun findPromo(code: String): PromoCode? {
        val normalized = code.trim().uppercase()
        return promoCodes.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
    }
}
