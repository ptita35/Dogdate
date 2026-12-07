package com.example.billing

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SubscriptionTier {
    FREE,
    PREMIUM,
    PRO
}

object SubscriptionCatalog {
    const val SKU_PREMIUM_MONTHLY = "dogdate_premium_monthly"
    const val SKU_PREMIUM_YEARLY = "dogdate_premium_yearly"
    const val SKU_PRO_MONTHLY = "dogdate_pro_monthly"
    const val SKU_PRO_YEARLY = "dogdate_pro_yearly"

    val PREMIUM_SKUS = setOf(SKU_PREMIUM_MONTHLY, SKU_PREMIUM_YEARLY)
    val PRO_SKUS = setOf(SKU_PRO_MONTHLY, SKU_PRO_YEARLY)
    val ALL_SUBSCRIPTION_SKUS = listOf(
        SKU_PREMIUM_MONTHLY,
        SKU_PREMIUM_YEARLY,
        SKU_PRO_MONTHLY,
        SKU_PRO_YEARLY
    )

    val INDICATIVE_PRICES: Map<String, String> = mapOf(
        SKU_PREMIUM_MONTHLY to "7,99 €/mois",
        SKU_PREMIUM_YEARLY to "49,99 €/an",
        SKU_PRO_MONTHLY to "14,99 €/mois",
        SKU_PRO_YEARLY to "119,99 €/an"
    )

    fun indicativePriceFor(sku: String): String = INDICATIVE_PRICES[sku] ?: "Voir Play Store"

    fun labelForSku(sku: String): String = when (sku) {
        SKU_PREMIUM_MONTHLY -> "DogDate Premium Mensuel"
        SKU_PREMIUM_YEARLY -> "DogDate Premium Annuel"
        SKU_PRO_MONTHLY -> "DogDate Pro Mensuel"
        SKU_PRO_YEARLY -> "DogDate Pro Annuel"
        else -> "Abonnement DogDate"
    }
}

data class PlayBillingUiState(
    val isBillingReady: Boolean = false,
    val isLoadingProducts: Boolean = false,
    val isProcessingPurchase: Boolean = false,
    val liveStoreAvailable: Boolean = false,
    val productPrices: Map<String, String> = emptyMap(),
    val activePurchasedSkus: Set<String> = emptySet(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class PlayBillingManager(
    context: Context,
    private val onEntitlementUpdated: (activeSkus: Set<String>, latestPurchasedSku: String?) -> Unit
) {
    companion object {
        private const val TAG = "PlayBillingManager"
    }

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(PlayBillingUiState())
    val state: StateFlow<PlayBillingUiState> = _state.asStateFlow()

    private var cachedProducts: Map<String, ProductDetails> = emptyMap()
    private var isConnecting = false

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchasesList(purchases.orEmpty(), latestTriggered = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = "Paiement annulé par l'utilisateur.",
                        errorMessage = null
                    )
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = "Abonnement déjà actif sur ce compte Google Play. Restauration en cours...",
                        errorMessage = null
                    )
                }
                queryActiveSubscriptions(userTriggered = true)
            }
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        liveStoreAvailable = false,
                        errorMessage = "Google Play Billing indisponible sur cet appareil (Play Store non configuré ou bloqué)."
                    )
                }
            }
            else -> {
                val msg = billingResult.debugMessage.ifBlank { "Code ${billingResult.responseCode}" }
                Log.w(TAG, "Purchase update error: $msg")
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        errorMessage = "Impossible de finaliser l'achat ($msg)."
                    )
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryProducts()
            queryActiveSubscriptions(userTriggered = false)
            return
        }
        if (isConnecting) return
        isConnecting = true
        _state.update { it.copy(isLoadingProducts = true, errorMessage = null) }

        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    isConnecting = false
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(isBillingReady = true) }
                        queryProducts()
                        queryActiveSubscriptions(userTriggered = false)
                    } else {
                        Log.w(TAG, "Billing setup unavailable: ${billingResult.responseCode} ${billingResult.debugMessage}")
                        _state.update {
                            it.copy(
                                isBillingReady = false,
                                isLoadingProducts = false,
                                liveStoreAvailable = false
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnecting = false
                    _state.update { it.copy(isBillingReady = false) }
                }
            })
        } catch (e: Exception) {
            isConnecting = false
            Log.e(TAG, "Error starting billing connection", e)
            _state.update {
                it.copy(
                    isBillingReady = false,
                    isLoadingProducts = false,
                    liveStoreAvailable = false
                )
            }
        }
    }

    fun queryProducts() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }
        _state.update { it.copy(isLoadingProducts = true) }

        val productList = SubscriptionCatalog.ALL_SUBSCRIPTION_SKUS.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = queryProductDetailsResult.productDetailsList
                val productMap = list.associateBy { it.productId }
                cachedProducts = productMap
                val prices = productMap.mapValues { (_, details) ->
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: SubscriptionCatalog.indicativePriceFor(details.productId)
                }
                _state.update {
                    it.copy(
                        isLoadingProducts = false,
                        liveStoreAvailable = list.isNotEmpty(),
                        productPrices = prices
                    )
                }
            } else {
                Log.w(TAG, "queryProductDetailsAsync failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
                _state.update {
                    it.copy(
                        isLoadingProducts = false,
                        liveStoreAvailable = false
                    )
                }
            }
        }
    }

    fun queryActiveSubscriptions(userTriggered: Boolean = false) {
        if (!billingClient.isReady) {
            if (userTriggered) {
                _state.update {
                    it.copy(
                        errorMessage = "Google Play Billing n'est pas disponible sur cet appareil pour restaurer les achats.",
                        statusMessage = null
                    )
                }
            }
            startConnection()
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchasesList(purchases, latestTriggered = false, notifyIfEmpty = userTriggered)
            } else if (userTriggered) {
                _state.update {
                    it.copy(
                        errorMessage = "Impossible de vérifier vos abonnements Google Play (code ${billingResult.responseCode}).",
                        statusMessage = null
                    )
                }
            }
        }
    }

    fun launchSubscriptionFlow(activity: Activity, productId: String) {
        _state.update { it.copy(errorMessage = null, statusMessage = null) }

        if (!billingClient.isReady) {
            _state.update {
                it.copy(
                    errorMessage = "Boutique Google Play indisponible sur cet appareil (émulateur ou Play Store non connecté).",
                    isProcessingPurchase = false
                )
            }
            startConnection()
            return
        }

        val productDetails = cachedProducts[productId]
        val offerToken = productDetails?.subscriptionOfferDetails?.firstOrNull()?.offerToken

        if (productDetails == null || offerToken.isNullOrBlank()) {
            queryProducts()
            _state.update {
                it.copy(
                    errorMessage = "Produit « $productId » non disponible via Google Play sur cette build (configurez l'abonnement dans la Google Play Console pour les tests réels).",
                    isProcessingPurchase = false
                )
            }
            return
        }

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .setOfferToken(offerToken)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        _state.update { it.copy(isProcessingPurchase = true) }
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isProcessingPurchase = false,
                    errorMessage = "Impossible d'ouvrir le paiement Google Play (${result.debugMessage.ifBlank { "code ${result.responseCode}" }})."
                )
            }
        }
    }

    private fun handlePurchasesList(
        purchases: List<Purchase>,
        latestTriggered: Boolean,
        notifyIfEmpty: Boolean = false
    ) {
        val activePurchasedSkus = linkedSetOf<String>()
        var hasPending = false
        var latestSku: String? = null

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    purchase.products.forEach { sku ->
                        activePurchasedSkus.add(sku)
                        latestSku = sku
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }

        _state.update {
            it.copy(
                isProcessingPurchase = false,
                activePurchasedSkus = activePurchasedSkus.toSet(),
                errorMessage = null,
                statusMessage = when {
                    hasPending && activePurchasedSkus.isEmpty() ->
                        "Paiement en attente de validation Google Play. Vos avantages seront débloqués dès confirmation."
                    latestTriggered && activePurchasedSkus.isNotEmpty() ->
                        "Abonnement ${SubscriptionCatalog.labelForSku(latestSku ?: "")} activé avec succès !"
                    notifyIfEmpty && activePurchasedSkus.isNotEmpty() ->
                        "Abonnement restauré (${activePurchasedSkus.size} actif(s))."
                    notifyIfEmpty && activePurchasedSkus.isEmpty() ->
                        "Aucun abonnement actif trouvé sur ce compte Google Play."
                    else -> it.statusMessage
                }
            )
        }

        if (activePurchasedSkus.isNotEmpty() || latestTriggered) {
            onEntitlementUpdated(activePurchasedSkus.toSet(), latestSku)
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "Failed to acknowledge purchase: ${result.responseCode} ${result.debugMessage}")
            }
        }
    }

    fun clearNotices() {
        _state.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun endConnection() {
        try {
            if (billingClient.isReady) {
                billingClient.endConnection()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error ending billing connection", e)
        }
    }
}
