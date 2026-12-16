package com.example.data.model

import com.example.ui.components.ProductArtKey

enum class ProductCategory(val title: String, val shortTitle: String, val etaLabel: String) {
    ALL("All Items", "All", "12-18 min"),
    VEGETABLES("Vegetables", "Veggies", "12 min"),
    FRUITS("Fresh Fruits", "Fruits", "12 min"),
    DAIRY("Dairy & Eggs", "Dairy", "12 min"),
    GROCERY("Grocery & Atta", "Grocery", "15 min"),
    FOOD_ZONE("Biryani & Pizza", "Food Zone", "22 min"),
    BAKERY("Cakes & Bakery", "Cakes", "25 min"),
    BEVERAGES("Cold Drinks", "Drinks", "12 min"),
    MEDICINES("Wellness & Meds", "Meds", "15 min")
}

data class ProductVariant(
    val label: String,
    val mrp: Int,
    val price: Int
) {
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) (((mrp - price) * 100f) / mrp).toInt() else 0
}

data class GroceryProduct(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: ProductCategory,
    val artKey: ProductArtKey,
    val variants: List<ProductVariant>,
    val rating: Float,
    val ratingCount: Int,
    val isPopular: Boolean = false,
    val isFlashDeal: Boolean = false,
    val isOrganic: Boolean = false,
    val originNote: String = "Farm sourced · Quality checked daily",
    val shelfLife: String = "Best consumed within 3–4 days"
)

data class ServicePackage(
    val id: String,
    val title: String,
    val duration: String,
    val price: Int,
    val mrp: Int
)

data class HomeService(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val rating: Float,
    val startingPrice: Int,
    val description: String,
    val packages: List<ServicePackage>
)

data class PromoCoupon(
    val code: String,
    val title: String,
    val description: String,
    val minOrder: Int,
    val flatDiscount: Int = 0,
    val percentDiscount: Int = 0,
    val maxDiscount: Int = 0,
    val freeDeliveryOnly: Boolean = false
)

data class OrderLineItem(
    val productId: String,
    val productName: String,
    val variantLabel: String,
    val quantity: Int,
    val unitPrice: Int,
    val unitMrp: Int
)

data class CartItemDetail(
    val product: GroceryProduct,
    val variant: ProductVariant,
    val quantity: Int
) {
    val lineTotal: Int get() = variant.price * quantity
    val lineMrp: Int get() = variant.mrp * quantity
    val lineSavings: Int get() = (variant.mrp - variant.price).coerceAtLeast(0) * quantity
}
