package com.example.myapplication

import android.app.Activity
import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Production-ready Google Play In-App Billing manager.
 * Connects directly to Google Play Services to query subscription products,
 * launch official Google Play payment bottom-sheets, acknowledge purchases,
 * and synchronize entitlement status with Firestore.
 */
class BillingManager(
    private val context: Context,
    private val coroutineScope: CoroutineScope,
    private val firestoreManager: FirestoreManager
) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "BillingManager"

        // Production In-App Subscription Product IDs
        const val PRODUCT_PRO_MONTHLY = "guardian_pro_monthly"
        const val PRODUCT_PRO_ANNUAL = "guardian_pro_annual"
    }

    private val _billingConnectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    val billingConnectionState: StateFlow<BillingConnectionState> = _billingConnectionState.asStateFlow()

    private val _availableProducts = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
    val availableProducts: StateFlow<Map<String, ProductDetails>> = _availableProducts.asStateFlow()

    private val _purchaseStatusMessage = MutableStateFlow<String?>(null)
    val purchaseStatusMessage: StateFlow<String?> = _purchaseStatusMessage.asStateFlow()

    private var currentParentEmail: String = ""

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    enum class BillingConnectionState {
        DISCONNECTED,
        CONNECTING,
        CONNECTED,
        UNAVAILABLE
    }

    fun initialize(parentEmail: String) {
        currentParentEmail = parentEmail
        startBillingConnection()
    }

    private fun startBillingConnection() {
        _billingConnectionState.value = BillingConnectionState.CONNECTING
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.i(TAG, "Google Play Billing client connected successfully.")
                    _billingConnectionState.value = BillingConnectionState.CONNECTED
                    querySubscriptionProducts()
                    queryExistingPurchases()
                } else {
                    Log.w(TAG, "Billing setup finished with code: ${billingResult.responseCode} - ${billingResult.debugMessage}")
                    _billingConnectionState.value = BillingConnectionState.UNAVAILABLE
                    _purchaseStatusMessage.value = "Google Play Store unavailable (${billingResult.debugMessage})"
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing service disconnected. Attempting auto-reconnect...")
                _billingConnectionState.value = BillingConnectionState.DISCONNECTED
            }
        })
    }

    private fun querySubscriptionProducts() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_PRO_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_PRO_ANNUAL)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val productMap = productDetailsList.associateBy { it.productId }
                _availableProducts.value = productMap
                Log.i(TAG, "Loaded ${productDetailsList.size} subscription products from Google Play.")
            } else {
                Log.w(TAG, "Failed to query products: ${billingResult.debugMessage}")
            }
        }
    }

    fun queryExistingPurchases() {
        if (!billingClient.isReady) return

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases)
            }
        }
    }

    /**
     * Launches the official Google Play Purchase flow for the specified subscription.
     */
    fun launchPurchaseFlow(activity: Activity, productId: String): Boolean {
        val productDetails = _availableProducts.value[productId]
        if (productDetails == null) {
            Log.w(TAG, "ProductDetails not found for: $productId")
            _purchaseStatusMessage.value = "Product details not loaded from Play Store."
            return false
        }

        val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken
        if (offerToken == null) {
            Log.w(TAG, "No active subscription offer found for $productId")
            _purchaseStatusMessage.value = "No active subscription offer found."
            return false
        }

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .setOfferToken(offerToken)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val responseCode = billingClient.launchBillingFlow(activity, billingFlowParams).responseCode
        return responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.i(TAG, "User canceled the purchase flow.")
                _purchaseStatusMessage.value = "Purchase was canceled."
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                Log.i(TAG, "Item already owned. Re-verifying active entitlement...")
                queryExistingPurchases()
            }
            else -> {
                Log.e(TAG, "Purchase failed: ${billingResult.responseCode} - ${billingResult.debugMessage}")
                _purchaseStatusMessage.value = "Purchase error: ${billingResult.debugMessage}"
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                if (!purchase.isAcknowledged) {
                    acknowledgePurchase(purchase)
                } else {
                    syncVerifiedEntitlement(purchase)
                }
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.acknowledgePurchase(acknowledgeParams) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.i(TAG, "Purchase successfully acknowledged: ${purchase.orderId}")
                syncVerifiedEntitlement(purchase)
            } else {
                Log.e(TAG, "Failed to acknowledge purchase: ${billingResult.debugMessage}")
            }
        }
    }

    private fun syncVerifiedEntitlement(purchase: Purchase) {
        if (currentParentEmail.isNotBlank()) {
            coroutineScope.launch(Dispatchers.IO) {
                firestoreManager.recordVerifiedPlayStorePurchase(
                    familyId = currentParentEmail,
                    orderId = purchase.orderId ?: purchase.purchaseToken.take(16),
                    purchaseToken = purchase.purchaseToken,
                    productIds = purchase.products,
                    purchaseTime = purchase.purchaseTime
                )
            }
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
