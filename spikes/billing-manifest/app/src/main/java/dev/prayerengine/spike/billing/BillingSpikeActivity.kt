package dev.prayerengine.spike.billing

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Spike B (kode sekali pakai): menguji alur dasar Google Play Billing
 * tanpa deklarasi android.permission.INTERNET di manifest aplikasi.
 *
 * Ganti [TEST_PRODUCT_ID] dengan ID produk in-app yang terdaftar di Play Console
 * pada jalur uji internal sebelum menjalankan uji perangkat fisik.
 */
class BillingSpikeActivity : Activity(), PurchasesUpdatedListener {

    companion object {
        // Placeholder ID produk sekali bayar (in-app) di Play Console internal testing.
        private const val TEST_PRODUCT_ID = "pro_supporter_once_test"
    }

    private lateinit var billingClient: BillingClient
    private lateinit var logView: TextView
    private var lastProductDetails: ProductDetails? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val btnConnect = Button(this).apply {
            text = "1. Connect BillingClient"
            setOnClickListener { connectBilling() }
        }
        val btnQueryProduct = Button(this).apply {
            text = "2. Query Product ($TEST_PRODUCT_ID)"
            setOnClickListener { queryProduct() }
        }
        val btnBuy = Button(this).apply {
            text = "3. Launch Billing Flow"
            setOnClickListener { launchPurchase() }
        }
        val btnQueryPurchases = Button(this).apply {
            text = "4. Query Purchases (Online/Offline)"
            setOnClickListener { queryOwnedPurchases() }
        }

        logView = TextView(this).apply {
            textSize = 12f
            setPadding(0, 24, 0, 0)
        }

        val scroll = ScrollView(this).apply { addView(logView) }

        root.addView(btnConnect)
        root.addView(btnQueryProduct)
        root.addView(btnBuy)
        root.addView(btnQueryPurchases)
        root.addView(scroll)
        setContentView(root)

        billingClient = BillingClient.newBuilder(this)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()

        appendLog("Spike B siap. Manifest aplikasi tidak mendeklarasikan INTERNET.")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::billingClient.isInitialized && billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    private fun connectBilling() {
        appendLog("Memulai startConnection()...")
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                appendLog("onBillingSetupFinished: code=${result.responseCode}, msg=${result.debugMessage}")
            }

            override fun onBillingServiceDisconnected() {
                appendLog("onBillingServiceDisconnected")
            }
        })
    }

    private fun queryProduct() {
        if (!billingClient.isReady) {
            appendLog("BillingClient belum ready. Jalankan Connect dulu.")
            return
        }
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(TEST_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        appendLog("Memanggil queryProductDetailsAsync($TEST_PRODUCT_ID)...")
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            val detailsList = queryResult.productDetailsList
            appendLog(
                "queryProductDetailsAsync: code=${result.responseCode}, " +
                    "count=${detailsList.size}, msg=${result.debugMessage}"
            )
            lastProductDetails = detailsList.firstOrNull()
            lastProductDetails?.let {
                appendLog("Produk ditemukan: id=${it.productId}, title=${it.title}")
            }
        }
    }

    private fun launchPurchase() {
        val details = lastProductDetails
        if (!billingClient.isReady || details == null) {
            appendLog("Belum siap beli: pastikan Connect dan Query Product berhasil.")
            return
        }
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        val result = billingClient.launchBillingFlow(this, flowParams)
        appendLog("launchBillingFlow: code=${result.responseCode}, msg=${result.debugMessage}")
    }

    private fun queryOwnedPurchases() {
        if (!billingClient.isReady) {
            appendLog("BillingClient belum ready. Jalankan Connect dulu.")
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        appendLog("Memanggil queryPurchasesAsync(INAPP)...")
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            appendLog(
                "queryPurchasesAsync: code=${result.responseCode}, " +
                    "count=${purchases.size}, msg=${result.debugMessage}"
            )
            purchases.forEach { p ->
                appendLog(
                    "  Purchase: products=${p.products}, state=${p.purchaseState}, " +
                        "acknowledged=${p.isAcknowledged}, orderId=${p.orderId}"
                )
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        appendLog(
            "onPurchasesUpdated: code=${result.responseCode}, " +
                "count=${purchases?.size ?: 0}, msg=${result.debugMessage}"
        )
        purchases?.forEach { purchase ->
            appendLog(
                "  Updated: products=${purchase.products}, state=${purchase.purchaseState}, " +
                    "acknowledged=${purchase.isAcknowledged}"
            )
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { ackResult ->
                    appendLog("acknowledgePurchase: code=${ackResult.responseCode}, msg=${ackResult.debugMessage}")
                }
            }
        }
    }

    private fun appendLog(message: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        runOnUiThread {
            logView.append("[$ts] $message\n")
        }
    }
}
