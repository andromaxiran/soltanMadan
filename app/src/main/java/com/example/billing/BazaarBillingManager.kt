package com.example.billing

import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultRegistry
import com.example.BuildConfig
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CoinPackSpec(
    val sku: String,
    val titleFa: String,
    val coins: Int,
    val priceLabelFa: String,
    val badgeFa: String? = null,
)

data class CoinExchangeSpec(
    val id: String,
    val coinsCost: Int,
    val moneyReward: Long,
    val labelFa: String,
)

object BazaarStoreCatalog {
    val coinPacks = listOf(
        CoinPackSpec("coins_500", "بسته ۵۰۰ سکه طلایی", 500, "۲۹٬۰۰۰ تومان"),
        CoinPackSpec("coins_1500", "بسته ۱٬۵۰۰ سکه طلایی", 1500, "۷۵٬۰۰۰ تومان", badgeFa = "پرفروش"),
        CoinPackSpec("coins_4000", "بسته ۴٬۰۰۰ سکه طلایی", 4000, "۱۶۹٬۰۰۰ تومان", badgeFa = "به‌صرفه"),
        CoinPackSpec("coins_10000", "خزانه ۱۰٬۰۰۰ سکه طلایی", 10000, "۳۴۹٬۰۰۰ تومان", badgeFa = "ویژه سلطان"),
    )

    val exchanges = listOf(
        CoinExchangeSpec("ex_6b", 100, 6_000_000_000L, "۱۰۰ سکه ← ۶ میلیارد تومان پول معدن"),
        CoinExchangeSpec("ex_22b", 300, 22_000_000_000L, "۳۰۰ سکه ← ۲۲ میلیارد تومان پول معدن"),
        CoinExchangeSpec("ex_65b", 750, 65_000_000_000L, "۷۵۰ سکه ← ۶۵ میلیارد تومان پول معدن"),
    )

    fun packBySku(sku: String): CoinPackSpec? = coinPacks.firstOrNull { it.sku == sku }
}

sealed interface BazaarConnectionState {
    data object Idle : BazaarConnectionState
    data object KeyMissing : BazaarConnectionState
    data object BazaarNotInstalled : BazaarConnectionState
    data object Connecting : BazaarConnectionState
    data object Connected : BazaarConnectionState
    data class Failed(val reasonFa: String) : BazaarConnectionState
}

class BazaarBillingManager(private val appContext: Context) {
    private var payment: Payment? = null
    private var connection: Connection? = null

    private val _connectionState = MutableStateFlow<BazaarConnectionState>(BazaarConnectionState.Idle)
    val connectionState: StateFlow<BazaarConnectionState> = _connectionState.asStateFlow()

    private fun isKeyConfigured(): Boolean {
        val key = BuildConfig.CAFEBAZAAR_RSA_KEY.trim()
        return key.isNotEmpty() && key != "YOUR_CAFEBAZAAR_RSA_PUBLIC_KEY"
    }

    private fun isBazaarInstalled(): Boolean = runCatching {
        appContext.packageManager.getPackageInfo("com.farsitel.bazaar", PackageManager.GET_ACTIVITIES)
        true
    }.getOrDefault(false)

    fun connect() {
        if (!isKeyConfigured()) {
            _connectionState.value = BazaarConnectionState.KeyMissing
            return
        }
        if (!isBazaarInstalled()) {
            _connectionState.value = BazaarConnectionState.BazaarNotInstalled
            return
        }
        if (_connectionState.value is BazaarConnectionState.Connected || _connectionState.value is BazaarConnectionState.Connecting) {
            return
        }
        _connectionState.value = BazaarConnectionState.Connecting
        runCatching {
            val securityCheck = SecurityCheck.Enable(rsaPublicKey = BuildConfig.CAFEBAZAAR_RSA_KEY.trim())
            val config = PaymentConfiguration(localSecurityCheck = securityCheck)
            val pay = Payment(context = appContext, config = config)
            payment = pay
            connection = pay.connect {
                connectionSucceed {
                    _connectionState.value = BazaarConnectionState.Connected
                }
                connectionFailed { throwable ->
                    _connectionState.value = BazaarConnectionState.Failed(
                        throwable.localizedMessage ?: "خطا در اتصال به کافه‌بازار",
                    )
                }
                disconnected {
                    _connectionState.value = BazaarConnectionState.Idle
                }
            }
        }.onFailure { err ->
            _connectionState.value = BazaarConnectionState.Failed(
                err.localizedMessage ?: "عدم امکان راه‌اندازی پرداخت کافه‌بازار",
            )
        }
    }

    fun purchaseCoinPack(
        registry: ActivityResultRegistry,
        sku: String,
        onResult: (success: Boolean, messageFa: String, grantedCoins: Int, purchaseToken: String?) -> Unit,
    ) {
        val pack = BazaarStoreCatalog.packBySku(sku)
        if (pack == null) {
            onResult(false, "شناسه بسته سکه نامعتبر است.", 0, null)
            return
        }
        if (!isKeyConfigured()) {
            onResult(
                false,
                "کلید RSA کافه‌بازار هنوز تنظیم نشده است. لطفاً CAFEBAZAAR_RSA_KEY را در پنل Secrets وارد کنید.",
                0,
                null,
            )
            return
        }
        if (!isBazaarInstalled()) {
            onResult(false, "اپلیکیشن کافه‌بازار روی این دستگاه نصب نیست.", 0, null)
            return
        }
        val pay = payment
        if (pay == null || _connectionState.value !is BazaarConnectionState.Connected) {
            connect()
            onResult(false, "در حال اتصال به سرویس پرداخت کافه‌بازار؛ لطفاً چند لحظه بعد دوباره تلاش کنید.", 0, null)
            return
        }

        val request = PurchaseRequest(
            productId = pack.sku,
            payload = "sultan_mine_${pack.sku}_${System.currentTimeMillis()}",
        )

        pay.purchaseProduct(
            registry = registry,
            request = request,
        ) {
            purchaseFlowBegan { }
            failedToBeginFlow { err ->
                onResult(false, "خطا در باز کردن صفحه پرداخت: ${err.localizedMessage ?: "نامشخص"}", 0, null)
            }
            purchaseSucceed { entity ->
                val token = entity.purchaseToken
                pay.consumeProduct(purchaseToken = token) {
                    consumeSucceed {
                        onResult(true, "پرداخت موفق! ${pack.titleFa} به حساب معدن اضافه شد.", pack.coins, token)
                    }
                    consumeFailed {
                        onResult(true, "پرداخت تأیید شد (${pack.titleFa}). در حال همگام‌سازی...", pack.coins, token)
                    }
                }
            }
            purchaseCanceled {
                onResult(false, "پرداخت توسط کاربر لغو شد.", 0, null)
            }
            purchaseFailed { err ->
                onResult(false, "پرداخت ناموفق: ${err.localizedMessage ?: "خطای کافه‌بازار"}", 0, null)
            }
        }
    }

    fun disconnect() {
        runCatching { connection?.disconnect() }
        connection = null
        payment = null
        if (_connectionState.value is BazaarConnectionState.Connected) {
            _connectionState.value = BazaarConnectionState.Idle
        }
    }
}
