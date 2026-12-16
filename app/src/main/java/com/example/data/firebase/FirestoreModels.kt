package com.example.data.firebase

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.example.data.model.ProductCategory
import com.example.ui.components.ProductArtKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@Immutable
@IgnoreExtraProperties
data class ProductDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val category: String = ProductCategory.VEGETABLES.name,
    val artKey: String = ProductArtKey.ONION.name,
    val unitLabel: String = "500 g",
    val price: Long = 1L,
    val mrp: Long = 1L,
    val stock: Long = 50L,
    val rating: Double = 4.7,
    val ratingCount: Long = 100L,
    val active: Boolean = true,
    val popular: Boolean = false,
    val flashDeal: Boolean = false,
    val organic: Boolean = false,
    val imageUrl: String? = null,
    val originNote: String? = null,
    val shelfLife: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: ProductCategory
        get() = ProductCategory.entries.firstOrNull { it.name == category } ?: ProductCategory.VEGETABLES

    val artKeyEnum: ProductArtKey
        get() = ProductArtKey.entries.firstOrNull { it.name == artKey } ?: ProductArtKey.ONION

    val priceInt: Int get() = price.toInt().coerceAtLeast(1)
    val mrpInt: Int get() = mrp.toInt().coerceAtLeast(priceInt)
    val stockInt: Int get() = stock.toInt().coerceAtLeast(0)
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) (((mrp - price) * 100.0) / mrp).toInt() else 0

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("name", name.trim().take(120))
        put("subtitle", subtitle.trim().take(200))
        put("category", categoryEnum.name)
        put("artKey", artKeyEnum.name)
        put("unitLabel", unitLabel.trim().take(40).ifBlank { "1 pack" })
        val safePrice = price.coerceIn(1L, 100000L)
        val safeMrp = mrp.coerceIn(safePrice, 100000L)
        put("price", safePrice)
        put("mrp", safeMrp)
        put("stock", stock.coerceIn(0L, 100000L))
        put("rating", rating.coerceIn(0.0, 5.0))
        put("ratingCount", ratingCount.coerceIn(0L, 1000000L))
        put("active", active)
        put("popular", popular)
        put("flashDeal", flashDeal)
        put("organic", organic)
        imageUrl?.trim()?.take(600)?.takeIf { it.isNotEmpty() }?.let { put("imageUrl", it) }
        originNote?.trim()?.take(180)?.takeIf { it.isNotEmpty() }?.let { put("originNote", it) }
        shelfLife?.trim()?.take(180)?.takeIf { it.isNotEmpty() }?.let { put("shelfLife", it) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("name", name.trim().take(120))
        put("subtitle", subtitle.trim().take(200))
        put("category", categoryEnum.name)
        put("artKey", artKeyEnum.name)
        put("unitLabel", unitLabel.trim().take(40).ifBlank { "1 pack" })
        val safePrice = price.coerceIn(1L, 100000L)
        val safeMrp = mrp.coerceIn(safePrice, 100000L)
        put("price", safePrice)
        put("mrp", safeMrp)
        put("stock", stock.coerceIn(0L, 100000L))
        put("rating", rating.coerceIn(0.0, 5.0))
        put("ratingCount", ratingCount.coerceIn(0L, 1000000L))
        put("active", active)
        put("popular", popular)
        put("flashDeal", flashDeal)
        put("organic", organic)
        imageUrl?.trim()?.take(600)?.takeIf { it.isNotEmpty() }?.let { put("imageUrl", it) }
        originNote?.trim()?.take(180)?.takeIf { it.isNotEmpty() }?.let { put("originNote", it) }
        shelfLife?.trim()?.take(180)?.takeIf { it.isNotEmpty() }?.let { put("shelfLife", it) }
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@Immutable
@IgnoreExtraProperties
data class CouponDoc(
    @DocumentId val id: String = "",
    val code: String = "",
    val title: String = "",
    val description: String = "",
    val minOrder: Long = 0L,
    val flatDiscount: Long = 0L,
    val percentDiscount: Long = 0L,
    val maxDiscount: Long = 0L,
    val freeDeliveryOnly: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "code" to code.trim().uppercase().take(24),
        "title" to title.trim().take(100),
        "description" to description.trim().take(200),
        "minOrder" to minOrder.coerceIn(0L, 100000L),
        "flatDiscount" to flatDiscount.coerceIn(0L, 50000L),
        "percentDiscount" to percentDiscount.coerceIn(0L, 90L),
        "maxDiscount" to maxDiscount.coerceIn(0L, 50000L),
        "freeDeliveryOnly" to freeDeliveryOnly,
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@Immutable
@IgnoreExtraProperties
data class OrderDoc(
    @DocumentId val id: String = "",
    val orderCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String? = null,
    val landmark: String? = null,
    val pincode: String? = null,
    val deliveryNotes: String? = null,
    val deliveryOtp: String? = null,
    val deliveryPartnerName: String? = null,
    val deliveryPartnerPhone: String? = null,
    val codCollected: Boolean = false,
    val itemsSummary: String = "",
    val itemsCount: Long = 1L,
    val subtotal: Long = 0L,
    val discountAmount: Long = 0L,
    val deliveryFee: Long = 0L,
    val grandTotal: Long = 0L,
    val paymentMethod: String = "Cash on Delivery",
    val addressText: String = "",
    val deliverySlot: String = "Express · 12-18 mins",
    val statusStep: Long = 0L,
    val statusLabel: String = "Confirmed",
    val couponCode: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("orderCode", orderCode.trim().take(32))
        put("userId", userId)
        put("customerName", customerName.trim().take(100).ifBlank { "Customer" })
        put("customerEmail", customerEmail.trim().take(160))
        customerPhone?.trim()?.take(20)?.takeIf { it.isNotEmpty() }?.let { put("customerPhone", it) }
        landmark?.trim()?.take(140)?.takeIf { it.isNotEmpty() }?.let { put("landmark", it) }
        pincode?.trim()?.take(16)?.takeIf { it.isNotEmpty() }?.let { put("pincode", it) }
        deliveryNotes?.trim()?.take(240)?.takeIf { it.isNotEmpty() }?.let { put("deliveryNotes", it) }
        deliveryOtp?.trim()?.take(8)?.takeIf { it.isNotEmpty() }?.let { put("deliveryOtp", it) }
        put("codCollected", false)
        put("itemsSummary", itemsSummary.trim().take(1000).ifBlank { "Grocery Order" })
        put("itemsCount", itemsCount.coerceIn(1L, 200L))
        put("subtotal", subtotal.coerceIn(0L, 500000L))
        put("discountAmount", discountAmount.coerceIn(0L, 500000L))
        put("deliveryFee", deliveryFee.coerceIn(0L, 10000L))
        put("grandTotal", grandTotal.coerceIn(0L, 500000L))
        val safePayment = if (paymentMethod in listOf("UPI", "Cash on Delivery", "Card")) paymentMethod else "Cash on Delivery"
        put("paymentMethod", safePayment)
        put("addressText", addressText.trim().take(300).ifBlank { "Default Delivery Address" })
        put("deliverySlot", deliverySlot.trim().take(80).ifBlank { "Express · 12-18 mins" })
        put("statusStep", 0L)
        put("statusLabel", "Confirmed")
        couponCode?.trim()?.take(24)?.takeIf { it.isNotEmpty() }?.let { put("couponCode", it) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@Immutable
@IgnoreExtraProperties
data class ServiceBookingDoc(
    @DocumentId val id: String = "",
    val bookingCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val serviceId: String = "",
    val serviceTitle: String = "",
    val packageTitle: String = "",
    val price: Long = 1L,
    val scheduledSlot: String = "",
    val addressText: String = "",
    val status: String = "Confirmed",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "bookingCode" to bookingCode.trim().take(32),
        "userId" to userId,
        "customerName" to customerName.trim().take(100).ifBlank { "Customer" },
        "serviceId" to serviceId.trim().take(60),
        "serviceTitle" to serviceTitle.trim().take(100),
        "packageTitle" to packageTitle.trim().take(140),
        "price" to price.coerceIn(1L, 100000L),
        "scheduledSlot" to scheduledSlot.trim().take(80).ifBlank { "Today · Next Slot" },
        "addressText" to addressText.trim().take(300).ifBlank { "Home Address" },
        "status" to "Confirmed",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@Immutable
@IgnoreExtraProperties
data class AddressDoc(
    @DocumentId val id: String = "",
    val label: String = "Home",
    val recipientName: String? = null,
    val phoneNumber: String? = null,
    val addressLine: String = "",
    val landmark: String = "",
    val pincode: String = "",
    val deliveryNotes: String? = null,
    val selected: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("label", label.trim().take(40).ifBlank { "Home" })
        recipientName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }?.let { put("recipientName", it) }
        phoneNumber?.trim()?.take(20)?.takeIf { it.isNotEmpty() }?.let { put("phoneNumber", it) }
        put("addressLine", addressLine.trim().take(240))
        put("landmark", landmark.trim().take(120))
        put("pincode", pincode.trim().take(16).ifBlank { "110001" })
        deliveryNotes?.trim()?.take(200)?.takeIf { it.isNotEmpty() }?.let { put("deliveryNotes", it) }
        put("selected", selected)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@Immutable
@IgnoreExtraProperties
data class CartItemDoc(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val unitLabel: String = "",
    val price: Long = 1L,
    val mrp: Long = 1L,
    val artKey: String = ProductArtKey.ONION.name,
    val imageUrl: String? = null,
    val quantity: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val lineTotal: Int get() = (price * quantity).toInt()
    val lineMrp: Int get() = (mrp * quantity).toInt()
    val lineSavings: Int get() = ((mrp - price).coerceAtLeast(0L) * quantity).toInt()
    val artKeyEnum: ProductArtKey
        get() = ProductArtKey.entries.firstOrNull { it.name == artKey } ?: ProductArtKey.ONION

    fun toWriteMap(): Map<String, Any> = buildMap {
        val safePrice = price.coerceIn(1L, 100000L)
        val safeMrp = mrp.coerceIn(safePrice, 100000L)
        put("productId", productId.trim().take(128))
        put("productName", productName.trim().take(120))
        put("unitLabel", unitLabel.trim().take(40).ifBlank { "1 pack" })
        put("price", safePrice)
        put("mrp", safeMrp)
        put("artKey", artKeyEnum.name)
        imageUrl?.trim()?.take(600)?.takeIf { it.isNotEmpty() }?.let { put("imageUrl", it) }
        put("quantity", quantity.coerceIn(1L, 50L))
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@Immutable
@IgnoreExtraProperties
data class WishlistDoc(
    @DocumentId val id: String = "",
    val productId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
