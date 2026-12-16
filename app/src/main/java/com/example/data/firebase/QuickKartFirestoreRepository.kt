package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.catalog.QuickKartCatalog
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class QuickKartFirestoreRepository(
    private val db: FirebaseFirestore
) {
    companion object {
        fun create(context: Context): QuickKartFirestoreRepository {
            val databaseId = context.getString(R.string.firestore_database_id)
            val firestore = FirebaseFirestore.getInstance(databaseId)
            return QuickKartFirestoreRepository(firestore)
        }
    }

    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    // --- ADMIN ROLE CHECK ---

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.isVerifiedBootstrapAdmin()) return true
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // --- USER PROFILE & INITIAL ADDRESS BOOTSTRAP ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val ref = db.collection("users").document(user.uid)
            val snap = ref.get().await()
            val displayName = user.displayName?.trim()?.take(100)?.ifBlank { "QuickKart Customer" }
                ?: "QuickKart Customer"
            val email = user.email?.trim()?.take(160) ?: ""
            val photoUrl = user.photoUrl?.toString()?.take(400)

            if (!snap.exists()) {
                val createMap = buildMap<String, Any> {
                    put("uid", user.uid)
                    put("displayName", displayName)
                    put("email", email)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            } else {
                val updateMap = buildMap<String, Any> {
                    put("displayName", displayName)
                    put("email", email)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(updateMap).await()
            }

            // Seed one default address if user has none yet
            val addrSnap = ref.collection("addresses").limit(1).get().await()
            if (addrSnap.isEmpty) {
                val defaultAddr = AddressDoc(
                    label = "Home",
                    addressLine = "Flat 402, Emerald Residency, Sector 18",
                    landmark = "Near Main Market Gate",
                    pincode = "201301",
                    selected = true
                )
                ref.collection("addresses").document("home_default").set(defaultAddr.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CATALOG (PRODUCTS) STREAMS & ADMIN CRUD ---

    fun observeActiveProducts(): Flow<List<ProductDoc>> =
        db.collection("products")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toObject(ProductDoc::class.java, estimate) }
                    .sortedWith(compareByDescending<ProductDoc> { it.popular }.thenBy { it.name })
            }

    fun observeAllProductsForAdmin(): Flow<List<ProductDoc>> =
        db.collection("products")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toObject(ProductDoc::class.java, estimate) }
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    suspend fun saveProduct(product: ProductDoc, isNew: Boolean): Result<Unit> {
        val docId = product.id.trim().ifBlank { "prod_${UUID.randomUUID().toString().take(8)}" }
        val path = "products/$docId"
        return try {
            val ref = db.collection("products").document(docId)
            if (isNew) {
                ref.set(product.toCreateMap()).await()
            } else {
                ref.update(product.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductQuickFields(
        productId: String,
        active: Boolean? = null,
        stock: Long? = null
    ): Result<Unit> {
        val path = "products/$productId"
        return try {
            val updates = buildMap<String, Any> {
                if (active != null) put("active", active)
                if (stock != null) put("stock", stock.coerceIn(0L, 100000L))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("products").document(productId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogAndCoupons(): Result<Int> {
        return try {
            var count = 0
            val batch = db.batch()
            QuickKartCatalog.products.forEach { prod ->
                val defaultVariant = prod.variants.first()
                val doc = ProductDoc(
                    id = prod.id,
                    name = prod.name,
                    subtitle = prod.subtitle,
                    category = prod.category.name,
                    artKey = prod.artKey.name,
                    unitLabel = defaultVariant.label,
                    price = defaultVariant.price.toLong(),
                    mrp = defaultVariant.mrp.toLong(),
                    stock = 65L,
                    rating = prod.rating.toDouble(),
                    ratingCount = prod.ratingCount.toLong(),
                    active = true,
                    popular = prod.isPopular,
                    flashDeal = prod.isFlashDeal,
                    organic = prod.isOrganic,
                    originNote = prod.originNote,
                    shelfLife = prod.shelfLife
                )
                val ref = db.collection("products").document(prod.id)
                batch.set(ref, doc.toCreateMap())
                count++
            }
            QuickKartCatalog.coupons.forEach { coupon ->
                val doc = CouponDoc(
                    id = coupon.code,
                    code = coupon.code,
                    title = coupon.title,
                    description = coupon.description,
                    minOrder = coupon.minOrder.toLong(),
                    flatDiscount = coupon.flatDiscount.toLong(),
                    percentDiscount = coupon.percentDiscount.toLong(),
                    maxDiscount = coupon.maxDiscount.toLong(),
                    freeDeliveryOnly = coupon.freeDeliveryOnly,
                    active = true
                )
                val ref = db.collection("coupons").document(coupon.code)
                batch.set(ref, doc.toCreateMap())
            }
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products/*")
            Result.failure(e)
        }
    }

    // --- COUPONS ---

    fun observeActiveCoupons(): Flow<List<CouponDoc>> =
        db.collection("coupons")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(CouponDoc::class.java, estimate) }
                    .sortedBy { it.minOrder }
            }

    fun observeAllCouponsForAdmin(): Flow<List<CouponDoc>> =
        db.collection("coupons")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(CouponDoc::class.java, estimate) }
                    .sortedBy { it.code }
            }

    suspend fun saveCoupon(coupon: CouponDoc): Result<Unit> {
        val codeId = coupon.code.trim().uppercase().replace(Regex("[^A-Z0-9_]"), "").take(24)
        if (codeId.isBlank()) return Result.failure(IllegalArgumentException("Coupon code is required"))
        val path = "coupons/$codeId"
        return try {
            db.collection("coupons").document(codeId)
                .set(coupon.copy(code = codeId).toCreateMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCouponActive(couponId: String, active: Boolean): Result<Unit> {
        val path = "coupons/$couponId"
        return try {
            db.collection("coupons").document(couponId)
                .update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCoupon(couponId: String): Result<Unit> {
        val path = "coupons/$couponId"
        return try {
            db.collection("coupons").document(couponId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CART (USER PRIVATE SUBCOLLECTION) ---

    fun observeUserCart(uid: String): Flow<List<CartItemDoc>> =
        db.collection("users").document(uid).collection("cart")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(CartItemDoc::class.java, estimate) }
                    .sortedBy { it.productName }
            }

    suspend fun setCartQuantity(uid: String, product: ProductDoc, newQuantity: Int): Result<Unit> {
        val docId = product.id.ifBlank { return Result.failure(IllegalArgumentException("Missing productId")) }
        val path = "users/$uid/cart/$docId"
        return try {
            val ref = db.collection("users").document(uid).collection("cart").document(docId)
            if (newQuantity <= 0) {
                ref.delete().await()
            } else {
                val item = CartItemDoc(
                    id = docId,
                    productId = docId,
                    productName = product.name,
                    unitLabel = product.unitLabel,
                    price = product.price,
                    mrp = product.mrp,
                    artKey = product.artKey,
                    imageUrl = product.imageUrl,
                    quantity = newQuantity.toLong().coerceIn(1L, 50L)
                )
                ref.set(item.toWriteMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartItemQuantity(uid: String, item: CartItemDoc, newQuantity: Int): Result<Unit> {
        val path = "users/$uid/cart/${item.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("cart").document(item.id)
            if (newQuantity <= 0) {
                ref.delete().await()
            } else {
                ref.set(item.copy(quantity = newQuantity.toLong().coerceIn(1L, 50L)).toWriteMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun clearUserCart(uid: String): Result<Unit> {
        val path = "users/$uid/cart"
        return try {
            val docs = db.collection("users").document(uid).collection("cart").get().await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- WISHLIST ---

    fun observeWishlistIds(uid: String): Flow<Set<String>> =
        db.collection("users").document(uid).collection("wishlist")
            .snapshots()
            .map { snap -> snap.documents.map { it.id }.toSet() }

    suspend fun toggleWishlist(uid: String, productId: String, currentlySaved: Boolean): Result<Unit> {
        val path = "users/$uid/wishlist/$productId"
        return try {
            val ref = db.collection("users").document(uid).collection("wishlist").document(productId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(mapOf("productId" to productId, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADDRESSES ---

    fun observeAddresses(uid: String): Flow<List<AddressDoc>> =
        db.collection("users").document(uid).collection("addresses")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(AddressDoc::class.java, estimate) }
                    .sortedByDescending { it.selected }
            }

    suspend fun addAddress(uid: String, address: AddressDoc): Result<Unit> {
        val docId = "addr_${UUID.randomUUID().toString().take(8)}"
        val path = "users/$uid/addresses/$docId"
        return try {
            val col = db.collection("users").document(uid).collection("addresses")
            val existing = col.get().await()
            val batch = db.batch()
            existing.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf("selected" to false, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.set(col.document(docId), address.copy(selected = true).toCreateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun selectAddress(uid: String, addressId: String): Result<Unit> {
        val path = "users/$uid/addresses/$addressId"
        return try {
            val col = db.collection("users").document(uid).collection("addresses")
            val existing = col.get().await()
            val batch = db.batch()
            existing.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf("selected" to (doc.id == addressId), "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ORDERS (USER & ADMIN LIVE SYNC) ---

    fun observeUserOrders(uid: String): Flow<List<OrderDoc>> =
        db.collection("orders")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(OrderDoc::class.java, estimate) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeAllOrdersForAdmin(): Flow<List<OrderDoc>> =
        db.collection("orders")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(OrderDoc::class.java, estimate) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun placeOrder(order: OrderDoc): Result<String> {
        val docId = "ord_${UUID.randomUUID().toString().take(10)}"
        val path = "orders/$docId"
        return try {
            db.collection("orders").document(docId).set(order.toCreateMap()).await()
            clearUserCart(order.userId)
            Result.success(order.orderCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, statusStep: Long, statusLabel: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "statusStep" to statusStep,
                        "statusLabel" to statusLabel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderDelivery(
        orderId: String,
        partnerName: String? = null,
        partnerPhone: String? = null,
        statusStep: Long? = null,
        statusLabel: String? = null,
        codCollected: Boolean? = null
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            val updates = buildMap<String, Any> {
                partnerName?.trim()?.take(80)?.takeIf { it.isNotEmpty() }?.let { put("deliveryPartnerName", it) }
                partnerPhone?.trim()?.take(20)?.takeIf { it.isNotEmpty() }?.let { put("deliveryPartnerPhone", it) }
                if (statusStep != null) put("statusStep", statusStep)
                if (!statusLabel.isNullOrBlank()) put("statusLabel", statusLabel)
                if (codCollected != null) put("codCollected", codCollected)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SERVICE BOOKINGS (USER & ADMIN LIVE SYNC) ---

    fun observeUserServiceBookings(uid: String): Flow<List<ServiceBookingDoc>> =
        db.collection("service_bookings")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(ServiceBookingDoc::class.java, estimate) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeAllServiceBookingsForAdmin(): Flow<List<ServiceBookingDoc>> =
        db.collection("service_bookings")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { it.toObject(ServiceBookingDoc::class.java, estimate) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun createServiceBooking(booking: ServiceBookingDoc): Result<String> {
        val docId = "bk_${UUID.randomUUID().toString().take(10)}"
        val path = "service_bookings/$docId"
        return try {
            db.collection("service_bookings").document(docId).set(booking.toCreateMap()).await()
            Result.success(booking.bookingCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateServiceBookingStatus(bookingId: String, status: String): Result<Unit> {
        val path = "service_bookings/$bookingId"
        return try {
            db.collection("service_bookings").document(bookingId)
                .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
