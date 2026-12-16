package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.catalog.QuickKartCatalog
import com.example.data.firebase.AddressDoc
import com.example.data.firebase.CartItemDoc
import com.example.data.firebase.CouponDoc
import com.example.data.firebase.OperationType
import com.example.data.firebase.OrderDoc
import com.example.data.firebase.ProductDoc
import com.example.data.firebase.QuickKartFirestoreRepository
import com.example.data.firebase.ServiceBookingDoc
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.isVerifiedBootstrapAdmin
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.data.model.ServicePackage
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppPanelMode { USER, ADMIN }
enum class UserTab { HOME, CATEGORIES, ORDERS, CART, ACCOUNT }
enum class AdminTab { DASHBOARD, ORDERS, DELIVERY, CATALOG, SERVICES }

@Immutable
data class CheckoutDeliveryData(
    val fullName: String,
    val phoneNumber: String,
    val fullAddress: String,
    val landmark: String,
    val pincode: String,
    val deliveryNotes: String,
    val deliverySlot: String
)

@Immutable
data class CartSummary(
    val items: List<CartItemDoc> = emptyList(),
    val totalItemCount: Int = 0,
    val itemSubtotal: Int = 0,
    val totalMrp: Int = 0,
    val productSavings: Int = 0,
    val appliedCoupon: CouponDoc? = null,
    val couponDiscount: Int = 0,
    val deliveryFee: Int = 0,
    val handlingFee: Int = 0,
    val grandTotal: Int = 0,
    val freeDeliveryRemaining: Int = 199
)

@Immutable
data class AdminMetrics(
    val totalRevenue: Long = 0L,
    val totalOrders: Int = 0,
    val pendingOrders: Int = 0,
    val deliveredOrders: Int = 0,
    val totalProducts: Int = 0,
    val lowStockProducts: Int = 0,
    val pendingBookings: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class QuickKartViewModel(
    private val repository: QuickKartFirestoreRepository,
    val user: FirebaseUser
) : ViewModel() {

    val uid: String = user.uid
    val displayName: String = user.displayName?.takeIf { it.isNotBlank() } ?: "QuickKart User"
    val userEmail: String = user.email.orEmpty()

    private val _isAdmin = MutableStateFlow(user.isVerifiedBootstrapAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _panelMode = MutableStateFlow(
        if (BuildConfig.APP_ROLE == "ADMIN") AppPanelMode.ADMIN else AppPanelMode.USER
    )
    val panelMode: StateFlow<AppPanelMode> = _panelMode.asStateFlow()

    private val _currentTab = MutableStateFlow(UserTab.HOME)
    val currentTab: StateFlow<UserTab> = _currentTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.DASHBOARD)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _appliedCouponCode = MutableStateFlow<String?>(null)
    val appliedCouponCode: StateFlow<String?> = _appliedCouponCode.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val homeServices: List<HomeService> = QuickKartCatalog.homeServices

    // --- SAFE FLOW WRAPPER (Two-Tier CancellationException Unwrapping) ---

    private fun <T> Flow<T>.safeStateIn(path: String, initial: T): StateFlow<T> =
        this.catch { error ->
            val firestoreEx = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreEx != null) {
                handleFirestoreError(firestoreEx, OperationType.LIST, path)
                _snackbarMessage.value = "Sync notice: ${firestoreEx.code.name.lowercase().replace('_', ' ')}"
                emit(initial)
            } else if (error is CancellationException) {
                throw error
            } else {
                handleFirestoreError(Exception(error), OperationType.LIST, path)
                emit(initial)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

    // --- USER PANEL LIVE FIRESTORE STREAMS ---

    val activeProducts: StateFlow<List<ProductDoc>> =
        repository.observeActiveProducts().safeStateIn("products(active)", emptyList())

    val activeCoupons: StateFlow<List<CouponDoc>> =
        repository.observeActiveCoupons().safeStateIn("coupons(active)", emptyList())

    val cartItems: StateFlow<List<CartItemDoc>> =
        repository.observeUserCart(uid).safeStateIn("users/$uid/cart", emptyList())

    val wishlistIds: StateFlow<Set<String>> =
        repository.observeWishlistIds(uid).safeStateIn("users/$uid/wishlist", emptySet())

    val addresses: StateFlow<List<AddressDoc>> =
        repository.observeAddresses(uid).safeStateIn("users/$uid/addresses", emptyList())

    val userOrders: StateFlow<List<OrderDoc>> =
        repository.observeUserOrders(uid).safeStateIn("orders(user=$uid)", emptyList())

    val userServiceBookings: StateFlow<List<ServiceBookingDoc>> =
        repository.observeUserServiceBookings(uid).safeStateIn("service_bookings(user=$uid)", emptyList())

    // --- ADMIN PANEL LIVE FIRESTORE STREAMS (strictly gated on verified admin role) ---

    val adminProducts: StateFlow<List<ProductDoc>> =
        isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllProductsForAdmin() else flowOf(emptyList())
        }.safeStateIn("products(admin)", emptyList())

    val adminOrders: StateFlow<List<OrderDoc>> =
        isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllOrdersForAdmin() else flowOf(emptyList())
        }.safeStateIn("orders(admin)", emptyList())

    val adminServiceBookings: StateFlow<List<ServiceBookingDoc>> =
        isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllServiceBookingsForAdmin() else flowOf(emptyList())
        }.safeStateIn("service_bookings(admin)", emptyList())

    val adminCoupons: StateFlow<List<CouponDoc>> =
        isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllCouponsForAdmin() else flowOf(emptyList())
        }.safeStateIn("coupons(admin)", emptyList())

    val adminMetrics: StateFlow<AdminMetrics> = combine(
        adminOrders,
        adminProducts,
        adminServiceBookings
    ) { orders, products, bookings ->
        val validOrders = orders.filter { it.statusStep >= 0 }
        AdminMetrics(
            totalRevenue = validOrders.sumOf { it.grandTotal },
            totalOrders = orders.size,
            pendingOrders = orders.count { it.statusStep in 0L..2L },
            deliveredOrders = orders.count { it.statusStep == 3L },
            totalProducts = products.size,
            lowStockProducts = products.count { it.stock <= 10L },
            pendingBookings = bookings.count { it.status == "Confirmed" || it.status == "In Progress" }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminMetrics())

    // --- DERIVED UI STATES ---

    val selectedAddress: StateFlow<AddressDoc?> = addresses
        .map { list -> list.firstOrNull { it.selected } ?: list.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cartQuantityMap: StateFlow<Map<String, Int>> = cartItems
        .map { items -> items.associate { it.productId to it.quantity.toInt() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val cartSummary: StateFlow<CartSummary> = combine(
        cartItems,
        activeCoupons,
        _appliedCouponCode
    ) { items, coupons, couponCode ->
        if (items.isEmpty()) {
            CartSummary()
        } else {
            val totalQty = items.sumOf { it.quantity.toInt() }
            val subtotal = items.sumOf { it.lineTotal }
            val totalMrp = items.sumOf { it.lineMrp }
            val savings = (totalMrp - subtotal).coerceAtLeast(0)
            val freeThreshold = 199
            val baseDelivery = if (subtotal >= freeThreshold) 0 else 19
            val handling = 5

            val coupon = couponCode?.let { code ->
                coupons.firstOrNull { it.code.equals(code, ignoreCase = true) }
            }
            var discount = 0
            var deliveryFee = baseDelivery
            var validCoupon: CouponDoc? = null

            if (coupon != null && subtotal >= coupon.minOrder.toInt()) {
                validCoupon = coupon
                if (coupon.freeDeliveryOnly) {
                    deliveryFee = 0
                } else if (coupon.flatDiscount > 0) {
                    discount = coupon.flatDiscount.toInt()
                } else if (coupon.percentDiscount > 0) {
                    val pct = (subtotal * coupon.percentDiscount.toInt()) / 100
                    discount = if (coupon.maxDiscount > 0) pct.coerceAtMost(coupon.maxDiscount.toInt()) else pct
                }
            }

            val grandTotal = (subtotal - discount + deliveryFee + handling).coerceAtLeast(0)
            CartSummary(
                items = items,
                totalItemCount = totalQty,
                itemSubtotal = subtotal,
                totalMrp = totalMrp,
                productSavings = savings,
                appliedCoupon = validCoupon,
                couponDiscount = discount,
                deliveryFee = deliveryFee,
                handlingFee = handling,
                grandTotal = grandTotal,
                freeDeliveryRemaining = (freeThreshold - subtotal).coerceAtLeast(0)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(user)
            val verifiedAdmin = repository.checkIsAdmin(user)
            _isAdmin.value = verifiedAdmin
        }
    }

    // --- NAVIGATION & MODE SWITCHING ---

    fun switchPanelMode(mode: AppPanelMode) {
        if (mode == AppPanelMode.ADMIN && !_isAdmin.value) {
            _snackbarMessage.value = "Admin access restricted to authorized store owners."
            return
        }
        _panelMode.value = mode
    }

    fun selectUserTab(tab: UserTab) {
        _currentTab.value = tab
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun selectCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun openCategoryInShop(category: ProductCategory) {
        _selectedCategory.value = category
        _currentTab.value = UserTab.CATEGORIES
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- USER CART & WISHLIST ACTIONS ---

    fun incrementProduct(product: ProductDoc) {
        val currentQty = cartQuantityMap.value[product.id] ?: 0
        if (currentQty >= product.stockInt && product.stockInt > 0) {
            _snackbarMessage.value = "Only ${product.stockInt} left in stock"
            return
        }
        viewModelScope.launch {
            repository.setCartQuantity(uid, product, currentQty + 1)
                .onFailure { _snackbarMessage.value = "Could not update cart. Try again." }
        }
    }

    fun decrementProduct(product: ProductDoc) {
        val currentQty = cartQuantityMap.value[product.id] ?: 0
        if (currentQty <= 0) return
        viewModelScope.launch {
            repository.setCartQuantity(uid, product, currentQty - 1)
                .onFailure { _snackbarMessage.value = "Could not update cart." }
        }
    }

    fun updateCartItemQty(item: CartItemDoc, delta: Int) {
        val next = (item.quantity.toInt() + delta).coerceAtLeast(0)
        viewModelScope.launch {
            repository.updateCartItemQuantity(uid, item, next)
                .onFailure { _snackbarMessage.value = "Could not update cart." }
        }
    }

    fun toggleWishlist(productId: String) {
        val saved = productId in wishlistIds.value
        viewModelScope.launch {
            repository.toggleWishlist(uid, productId, saved)
                .onSuccess {
                    _snackbarMessage.value = if (saved) "Removed from favorites" else "Saved to favorites"
                }
        }
    }

    fun applyCoupon(code: String) {
        val trimmed = code.trim().uppercase()
        if (trimmed.isEmpty()) {
            _appliedCouponCode.value = null
            return
        }
        val match = activeCoupons.value.firstOrNull { it.code.equals(trimmed, ignoreCase = true) }
        if (match == null) {
            _snackbarMessage.value = "Coupon '$trimmed' is not active or invalid"
            return
        }
        if (cartSummary.value.itemSubtotal < match.minOrder.toInt()) {
            _snackbarMessage.value = "Add ₹${match.minOrder - cartSummary.value.itemSubtotal} more to use ${match.code}"
            return
        }
        _appliedCouponCode.value = match.code
        _snackbarMessage.value = "Coupon ${match.code} applied!"
    }

    fun removeCoupon() {
        _appliedCouponCode.value = null
        _snackbarMessage.value = "Coupon removed"
    }

    // --- ADDRESS & ORDER CHECKOUT ---

    fun addAddress(label: String, addressLine: String, landmark: String, pincode: String) {
        if (addressLine.isBlank()) {
            _snackbarMessage.value = "Please enter your street / flat address"
            return
        }
        viewModelScope.launch {
            val doc = AddressDoc(
                label = label.ifBlank { "Home" },
                addressLine = addressLine.trim(),
                landmark = landmark.trim(),
                pincode = pincode.trim().ifBlank { "110001" },
                selected = true
            )
            repository.addAddress(uid, doc)
                .onSuccess { _snackbarMessage.value = "${doc.label} address saved" }
                .onFailure { _snackbarMessage.value = "Could not save address" }
        }
    }

    fun selectAddress(addressId: String) {
        viewModelScope.launch {
            repository.selectAddress(uid, addressId)
        }
    }

    fun placeOrder(data: CheckoutDeliveryData, onSuccess: (String) -> Unit) {
        val summary = cartSummary.value
        if (summary.items.isEmpty()) {
            _snackbarMessage.value = "Your cart is empty"
            return
        }
        val cleanName = data.fullName.trim()
        val cleanPhone = data.phoneNumber.filter { it.isDigit() }
        val cleanAddress = data.fullAddress.trim()
        val cleanLandmark = data.landmark.trim()
        val cleanPincode = data.pincode.filter { it.isDigit() }
        val cleanNotes = data.deliveryNotes.trim()

        if (cleanName.length < 2) {
            _snackbarMessage.value = "Please enter your full name before placing the order"
            return
        }
        if (cleanPhone.length != 10) {
            _snackbarMessage.value = "Please enter a valid 10-digit mobile number"
            return
        }
        if (cleanAddress.length < 8) {
            _snackbarMessage.value = "Please enter your complete house / street address"
            return
        }
        if (cleanLandmark.length < 3) {
            _snackbarMessage.value = "Please enter a nearby landmark for fast delivery"
            return
        }
        if (cleanPincode.length != 6) {
            _snackbarMessage.value = "Please enter a valid 6-digit pincode"
            return
        }

        val itemsText = summary.items.joinToString(", ") {
            "${it.productName} (${it.unitLabel}) ×${it.quantity}"
        }
        val orderCode = "QK-${Random.nextInt(1000, 9999)}"
        val deliveryOtp = Random.nextInt(1000, 9999).toString()
        val order = OrderDoc(
            orderCode = orderCode,
            userId = uid,
            customerName = cleanName,
            customerEmail = userEmail,
            customerPhone = cleanPhone,
            landmark = cleanLandmark,
            pincode = cleanPincode,
            deliveryNotes = cleanNotes.ifBlank { null },
            deliveryOtp = deliveryOtp,
            codCollected = false,
            itemsSummary = itemsText,
            itemsCount = summary.totalItemCount.toLong(),
            subtotal = summary.itemSubtotal.toLong(),
            discountAmount = summary.couponDiscount.toLong(),
            deliveryFee = (summary.deliveryFee + summary.handlingFee).toLong(),
            grandTotal = summary.grandTotal.toLong(),
            paymentMethod = "Cash on Delivery",
            addressText = cleanAddress,
            deliverySlot = data.deliverySlot,
            statusStep = 0L,
            statusLabel = "Confirmed",
            couponCode = summary.appliedCoupon?.code
        )

        viewModelScope.launch {
            _isBusy.value = true
            // Save verified customer delivery details for quick reuse next time
            val currentAddr = selectedAddress.value
            val needsSaveAddr = currentAddr == null ||
                currentAddr.recipientName != cleanName ||
                currentAddr.phoneNumber != cleanPhone ||
                currentAddr.addressLine != cleanAddress ||
                currentAddr.landmark != cleanLandmark ||
                currentAddr.pincode != cleanPincode
            if (needsSaveAddr) {
                repository.addAddress(
                    uid,
                    AddressDoc(
                        label = currentAddr?.label?.ifBlank { "Home" } ?: "Home",
                        recipientName = cleanName,
                        phoneNumber = cleanPhone,
                        addressLine = cleanAddress,
                        landmark = cleanLandmark,
                        pincode = cleanPincode,
                        deliveryNotes = cleanNotes.ifBlank { null },
                        selected = true
                    )
                )
            }

            repository.placeOrder(order)
                .onSuccess { code ->
                    _appliedCouponCode.value = null
                    _snackbarMessage.value = "COD Order $code placed! Delivery OTP: $deliveryOtp"
                    onSuccess(code)
                    _currentTab.value = UserTab.ORDERS
                }
                .onFailure {
                    _snackbarMessage.value = "Order failed. Please check connection & retry."
                }
            _isBusy.value = false
        }
    }

    fun cancelOwnOrder(order: OrderDoc) {
        if (order.statusStep != 0L) {
            _snackbarMessage.value = "Order can only be cancelled before packing starts"
            return
        }
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, -1L, "Cancelled")
                .onSuccess { _snackbarMessage.value = "Order ${order.orderCode} cancelled" }
                .onFailure { _snackbarMessage.value = "Could not cancel order" }
        }
    }

    fun bookHomeService(service: HomeService, pkg: ServicePackage, slot: String, onBooked: (String) -> Unit) {
        val addrText = selectedAddress.value?.let {
            "${it.label}: ${it.addressLine}, ${it.pincode}"
        } ?: "Home Address"
        val code = "SV-${Random.nextInt(1000, 9999)}"
        val booking = ServiceBookingDoc(
            bookingCode = code,
            userId = uid,
            customerName = displayName,
            serviceId = service.id,
            serviceTitle = service.title,
            packageTitle = pkg.title,
            price = pkg.price.toLong(),
            scheduledSlot = slot,
            addressText = addrText,
            status = "Confirmed"
        )
        viewModelScope.launch {
            _isBusy.value = true
            repository.createServiceBooking(booking)
                .onSuccess {
                    _snackbarMessage.value = "${service.title} booked ($code)!"
                    onBooked(code)
                }
                .onFailure { _snackbarMessage.value = "Booking failed. Try again." }
            _isBusy.value = false
        }
    }

    fun cancelOwnServiceBooking(booking: ServiceBookingDoc) {
        if (booking.status != "Confirmed") return
        viewModelScope.launch {
            repository.updateServiceBookingStatus(booking.id, "Cancelled")
                .onSuccess { _snackbarMessage.value = "Booking ${booking.bookingCode} cancelled" }
        }
    }

    // --- ADMIN PANEL ACTIONS ---

    fun adminSeedCatalog() {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedDefaultCatalogAndCoupons()
                .onSuccess { count ->
                    _snackbarMessage.value = "Synced $count products & 3 coupons live to Firebase!"
                }
                .onFailure {
                    _snackbarMessage.value = "Seeding failed: ${it.message ?: "Permission denied"}"
                }
            _isBusy.value = false
        }
    }

    fun adminSaveProduct(product: ProductDoc, isNew: Boolean, onDone: () -> Unit) {
        if (!_isAdmin.value) return
        if (product.name.isBlank()) {
            _snackbarMessage.value = "Product name is required"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveProduct(product, isNew)
                .onSuccess {
                    _snackbarMessage.value = if (isNew) "Added '${product.name}' live!" else "Updated '${product.name}'"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = "Could not save product" }
            _isBusy.value = false
        }
    }

    fun adminToggleProductActive(product: ProductDoc) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateProductQuickFields(product.id, active = !product.active)
                .onSuccess {
                    _snackbarMessage.value = if (!product.active) "${product.name} is now LIVE" else "${product.name} hidden from store"
                }
        }
    }

    fun adminAdjustStock(product: ProductDoc, delta: Long) {
        if (!_isAdmin.value) return
        val next = (product.stock + delta).coerceIn(0L, 100000L)
        viewModelScope.launch {
            repository.updateProductQuickFields(product.id, stock = next)
        }
    }

    fun adminDeleteProduct(product: ProductDoc) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.deleteProduct(product.id)
                .onSuccess { _snackbarMessage.value = "Deleted '${product.name}'" }
        }
    }

    fun adminUpdateOrderStatus(order: OrderDoc, step: Long, label: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, step, label)
                .onSuccess { _snackbarMessage.value = "Order ${order.orderCode} → $label" }
                .onFailure { _snackbarMessage.value = "Failed to update order status" }
        }
    }

    fun adminAssignDeliveryPartner(
        order: OrderDoc,
        partnerName: String,
        partnerPhone: String,
        markOutForDelivery: Boolean
    ) {
        if (!_isAdmin.value) return
        val cleanName = partnerName.trim()
        val cleanPhone = partnerPhone.filter { it.isDigit() }
        if (cleanName.length < 2 || cleanPhone.length < 10) {
            _snackbarMessage.value = "Enter valid rider name and 10-digit mobile number"
            return
        }
        viewModelScope.launch {
            val nextStep = if (markOutForDelivery) 2L else order.statusStep.coerceAtLeast(1L)
            val nextLabel = when (nextStep) {
                2L -> "On the Way"
                1L -> "Packing"
                else -> order.statusLabel
            }
            repository.updateOrderDelivery(
                orderId = order.id,
                partnerName = cleanName,
                partnerPhone = cleanPhone,
                statusStep = nextStep,
                statusLabel = nextLabel
            ).onSuccess {
                _snackbarMessage.value = "Assigned $cleanName to ${order.orderCode} ($nextLabel)"
            }.onFailure {
                _snackbarMessage.value = "Could not assign delivery partner"
            }
        }
    }

    fun adminMarkCodDelivered(order: OrderDoc) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateOrderDelivery(
                orderId = order.id,
                statusStep = 3L,
                statusLabel = "Delivered",
                codCollected = true
            ).onSuccess {
                _snackbarMessage.value = "Order ${order.orderCode} Delivered · ₹${order.grandTotal} COD Collected!"
            }.onFailure {
                _snackbarMessage.value = "Failed to complete COD delivery"
            }
        }
    }

    fun adminUpdateServiceStatus(booking: ServiceBookingDoc, status: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateServiceBookingStatus(booking.id, status)
                .onSuccess { _snackbarMessage.value = "Booking ${booking.bookingCode} → $status" }
        }
    }

    fun adminSaveCoupon(coupon: CouponDoc, onDone: () -> Unit) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveCoupon(coupon)
                .onSuccess {
                    _snackbarMessage.value = "Coupon ${coupon.code.uppercase()} published live!"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = "Could not save coupon" }
            _isBusy.value = false
        }
    }

    fun adminToggleCoupon(coupon: CouponDoc) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.toggleCouponActive(coupon.id, !coupon.active)
        }
    }

    fun adminDeleteCoupon(coupon: CouponDoc) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.deleteCoupon(coupon.id)
                .onSuccess { _snackbarMessage.value = "Removed coupon ${coupon.code}" }
        }
    }
}
