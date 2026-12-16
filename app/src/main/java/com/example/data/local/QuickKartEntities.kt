package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items", primaryKeys = ["productId", "variantLabel"])
data class CartItemEntity(
    val productId: String,
    val variantLabel: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String, // Home, Work, Other
    val recipientName: String,
    val phone: String,
    val houseAndStreet: String,
    val landmark: String,
    val cityAndPincode: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val serializedItems: String, // encoded line items
    val itemCount: Int,
    val subtotal: Int,
    val mrpSavings: Int,
    val couponCode: String?,
    val couponDiscount: Int,
    val deliveryFee: Int,
    val handlingFee: Int,
    val tipAmount: Int,
    val grandTotal: Int,
    val paymentMethod: String,
    val addressSummary: String,
    val deliveryInstruction: String,
    val statusStep: Int, // 0=Confirmed, 1=Packing, 2=Out for Delivery, 3=Delivered
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_bookings")
data class ServiceBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingCode: String,
    val serviceId: String,
    val serviceTitle: String,
    val packageTitle: String,
    val price: Int,
    val scheduledDate: String,
    val timeSlot: String,
    val addressSummary: String,
    val notes: String,
    val status: String, // Confirmed, Technician Assigned, Completed, Cancelled
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "product_ratings")
data class ProductRatingEntity(
    @PrimaryKey val productId: String,
    val stars: Int
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val phone: String,
    val email: String,
    val darkModePreference: Int = 0 // 0=System, 1=Light, 2=Dark
)
