package com.example.services

/**
 * Future-ready Billing service interface for the $2.00 one-time "Remove Ads Forever" purchase.
 *
 * DROP-IN LOCATION:
 * - Replace `LocalBillingServiceStub` with Google Play Billing Library, Stripe PaymentSheet,
 *   or RevenueCat SDK implementation. Never hardcode live secret keys in client code.
 */
enum class PaymentMethodOption(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val subtitleEn: String,
) {
    CARD("card", "Credit / Debit Card", "بطاقة ائتمان / مدى", "Visa • Mastercard"),
    GOOGLE_PAY("gpay", "Google Pay", "Google Pay", "Instant Express Checkout"),
    APPLE_PAY("apay", "Apple Pay", "Apple Pay", "Cross-platform Web / iOS stub"),
    PAYPAL("paypal", "PayPal", "PayPal", "One-time secure billing"),
    LOCAL_PAY("local", "Local / Mobile Wallet", "محفظة محلية / جوال", "Regional carrier / wallet stub"),
}

data class BillingResult(
    val success: Boolean,
    val message: String,
)

interface BillingService {
    val oneTimePriceDisplay: String
    suspend fun purchaseRemoveAds(method: PaymentMethodOption): BillingResult
    suspend fun restorePurchases(): BillingResult
}

class LocalBillingServiceStub : BillingService {
    override val oneTimePriceDisplay: String = "$2.00"

    override suspend fun purchaseRemoveAds(method: PaymentMethodOption): BillingResult =
        BillingResult(
            success = true,
            message = "Stub purchase verified via ${method.labelEn} (preview mode — no real charge).",
        )

    override suspend fun restorePurchases(): BillingResult =
        BillingResult(
            success = true,
            message = "Restore checked (no live store connected yet).",
        )
}
