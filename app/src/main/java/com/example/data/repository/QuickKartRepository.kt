package com.example.data.repository

import com.example.data.catalog.QuickKartCatalog
import com.example.data.local.AddressEntity
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProductRatingEntity
import com.example.data.local.QuickKartDao
import com.example.data.local.ServiceBookingEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WishlistEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.OrderLineItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuickKartRepository(private val dao: QuickKartDao) {

    val cartItems: Flow<List<CartItemDetail>> = dao.observeCartItems().map { entities ->
        entities.mapNotNull { entity ->
            val product = QuickKartCatalog.findProduct(entity.productId) ?: return@mapNotNull null
            val variant = product.variants.firstOrNull { it.label == entity.variantLabel }
                ?: product.variants.first()
            CartItemDetail(product = product, variant = variant, quantity = entity.quantity)
        }
    }

    val wishlistIds: Flow<Set<String>> = dao.observeWishlist().map { list ->
        list.map { it.productId }.toSet()
    }

    val addresses: Flow<List<AddressEntity>> = dao.observeAddresses()

    val orders: Flow<List<OrderEntity>> = dao.observeOrders()

    val serviceBookings: Flow<List<ServiceBookingEntity>> = dao.observeServiceBookings()

    val userRatings: Flow<Map<String, Int>> = dao.observeRatings().map { list ->
        list.associate { it.productId to it.stars }
    }

    val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()

    suspend fun ensureSeedData() {
        if (dao.countAddresses() == 0) {
            dao.insertAddress(
                AddressEntity(
                    label = "Home",
                    recipientName = "Aarav Sharma",
                    phone = "+91 98765 43210",
                    houseAndStreet = "Flat 402, Emerald Residency, Gomti Nagar",
                    landmark = "Near Phoenix Palassio",
                    cityAndPincode = "Lucknow, Uttar Pradesh 226010",
                    isDefault = true
                )
            )
            dao.insertAddress(
                AddressEntity(
                    label = "Work",
                    recipientName = "Aarav Sharma",
                    phone = "+91 98765 43210",
                    houseAndStreet = "Tower B, 6th Floor, Vibhuti Khand",
                    landmark = "Opp. Cyber Heights",
                    cityAndPincode = "Lucknow, Uttar Pradesh 226010",
                    isDefault = false
                )
            )
            dao.upsertUserProfile(
                UserProfileEntity(
                    id = 1,
                    fullName = "Aarav Sharma",
                    phone = "+91 98765 43210",
                    email = "aarav.sharma@quickkart24.in",
                    darkModePreference = 1
                )
            )
        }
    }

    suspend fun setCartQuantity(productId: String, variantLabel: String, newQty: Int) {
        if (newQty <= 0) {
            dao.deleteCartItem(productId, variantLabel)
        } else {
            dao.upsertCartItem(
                CartItemEntity(
                    productId = productId,
                    variantLabel = variantLabel,
                    quantity = newQty
                )
            )
        }
    }

    suspend fun clearCart() = dao.clearCart()

    suspend fun toggleWishlist(productId: String, currentlyWishlisted: Boolean) {
        if (currentlyWishlisted) {
            dao.removeWishlist(productId)
        } else {
            dao.addWishlist(WishlistEntity(productId = productId))
        }
    }

    suspend fun saveAddress(address: AddressEntity, makeDefault: Boolean) {
        if (makeDefault) {
            dao.clearDefaultAddresses()
        }
        val id = dao.insertAddress(address.copy(isDefault = makeDefault))
        if (makeDefault) {
            dao.setDefaultAddress(id)
        }
    }

    suspend fun selectDefaultAddress(addressId: Long) {
        dao.clearDefaultAddresses()
        dao.setDefaultAddress(addressId)
    }

    suspend fun deleteAddress(addressId: Long) {
        dao.deleteAddress(addressId)
    }

    suspend fun placeOrder(order: OrderEntity): Long {
        val orderId = dao.insertOrder(order)
        dao.clearCart()
        return orderId
    }

    suspend fun updateOrderStatus(orderId: Long, nextStep: Int) {
        dao.updateOrderStatus(orderId, nextStep.coerceIn(0, 3))
    }

    suspend fun createServiceBooking(booking: ServiceBookingEntity): Long {
        return dao.insertServiceBooking(booking)
    }

    suspend fun updateServiceBookingStatus(bookingId: Long, status: String) {
        dao.updateServiceStatus(bookingId, status)
    }

    suspend fun rateProduct(productId: String, stars: Int) {
        dao.upsertRating(ProductRatingEntity(productId = productId, stars = stars.coerceIn(1, 5)))
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.upsertUserProfile(profile)
    }

    companion object {
        fun encodeLineItems(items: List<OrderLineItem>): String {
            return items.joinToString(separator = ";;") { item ->
                listOf(
                    item.productId,
                    item.productName.replace("|", " ").replace(";;", " "),
                    item.variantLabel.replace("|", " "),
                    item.quantity.toString(),
                    item.unitPrice.toString(),
                    item.unitMrp.toString()
                ).joinToString("|")
            }
        }

        fun decodeLineItems(raw: String): List<OrderLineItem> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";;").mapNotNull { chunk ->
                val parts = chunk.split("|")
                if (parts.size < 6) return@mapNotNull null
                OrderLineItem(
                    productId = parts[0],
                    productName = parts[1],
                    variantLabel = parts[2],
                    quantity = parts[3].toIntOrNull() ?: 1,
                    unitPrice = parts[4].toIntOrNull() ?: 0,
                    unitMrp = parts[5].toIntOrNull() ?: 0
                )
            }
        }
    }
}
