package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.QuickKartCatalog
import com.example.data.local.AddressEntity
import com.example.data.local.OrderEntity
import com.example.data.local.QuickKartDatabase
import com.example.data.local.ServiceBookingEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.HomeService
import com.example.data.model.OrderLineItem
import com.example.data.model.ProductCategory
import com.example.data.model.PromoCoupon
import com.example.data.model.ServicePackage
import com.example.data.repository.QuickKartRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab { HOME, CATEGORIES, ORDERS, CART, ACCOUNT }

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    DISCOUNT("Biggest Discount")
}

data class CartPricingSummary(
    val itemCount: Int = 0,
    val subtotal: Int = 0,
    val totalMrp: Int = 0,
    val mrpSavings: Int = 0,
    val deliveryFee: Int = 0,
    val handlingFee: Int = 0,
    val couponDiscount: Int = 0,
    val tipAmount: Int = 0,
    val grandTotal: Int = 0,
    val freeDeliveryRemaining: Int = 199,
    val totalSavings: Int = 0,
    val appliedCoupon: PromoCoupon? = null
)

class QuickKartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuickKartRepository(
        QuickKartDatabase.getInstance(application).quickKartDao()
    )

    val allProducts: List<GroceryProduct> = QuickKartCatalog.products
    val allServices: List<HomeService> = QuickKartCatalog.homeServices
    val availableCoupons: List<PromoCoupon> = QuickKartCatalog.coupons

    // Navigation & UI state
    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedHomeCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedHomeCategory: StateFlow<ProductCategory> = _selectedHomeCategory.asStateFlow()

    private val _selectedCatalogCategory = MutableStateFlow(ProductCategory.VEGETABLES)
    val selectedCatalogCategory: StateFlow<ProductCategory> = _selectedCatalogCategory.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchSort = MutableStateFlow(SortOption.RELEVANCE)
    val searchSort: StateFlow<SortOption> = _searchSort.asStateFlow()

    private val _searchFilterTag = MutableStateFlow("All")
    val searchFilterTag: StateFlow<String> = _searchFilterTag.asStateFlow()

    // Active product variant selections per productId
    private val _selectedVariants = MutableStateFlow<Map<String, Int>>(emptyMap())
    val selectedVariants: StateFlow<Map<String, Int>> = _selectedVariants.asStateFlow()

    // Modals / Sheets
    private val _activeProductDetail = MutableStateFlow<GroceryProduct?>(null)
    val activeProductDetail: StateFlow<GroceryProduct?> = _activeProductDetail.asStateFlow()

    private val _activeServiceToBook = MutableStateFlow<HomeService?>(null)
    val activeServiceToBook: StateFlow<HomeService?> = _activeServiceToBook.asStateFlow()

    private val _showAddressSheet = MutableStateFlow(false)
    val showAddressSheet: StateFlow<Boolean> = _showAddressSheet.asStateFlow()

    private val _showWishlistSheet = MutableStateFlow(false)
    val showWishlistSheet: StateFlow<Boolean> = _showWishlistSheet.asStateFlow()

    // Checkout options
    private val _appliedCouponCode = MutableStateFlow<String?>(null)
    val appliedCouponCode: StateFlow<String?> = _appliedCouponCode.asStateFlow()

    private val _selectedTip = MutableStateFlow(0)
    val selectedTip: StateFlow<Int> = _selectedTip.asStateFlow()

    private val _selectedInstruction = MutableStateFlow("Leave at door")
    val selectedInstruction: StateFlow<String> = _selectedInstruction.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow("UPI (GPay / PhonePe)")
    val selectedPaymentMethod: StateFlow<String> = _selectedPaymentMethod.asStateFlow()

    // Flash sale countdown seconds
    private val _flashCountdownSec = MutableStateFlow(6138L) // 01:42:18
    val flashCountdownSec: StateFlow<Long> = _flashCountdownSec.asStateFlow()

    // Snackbar messages
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    // Persisted Room streams
    val cartItems: StateFlow<List<CartItemDetail>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<Set<String>> = repository.wishlistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val addresses: StateFlow<List<AddressEntity>> = repository.addresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceBookings: StateFlow<List<ServiceBookingEntity>> = repository.serviceBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRatings: StateFlow<Map<String, Int>> = repository.userRatings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val userProfile: StateFlow<UserProfileEntity> = repository.userProfile
        .combine(MutableStateFlow(Unit)) { profile, _ ->
            profile ?: UserProfileEntity(
                id = 1,
                fullName = "Aarav Sharma",
                phone = "+91 98765 43210",
                email = "aarav.sharma@quickkart24.in",
                darkModePreference = 1
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            UserProfileEntity(1, "Aarav Sharma", "+91 98765 43210", "aarav.sharma@quickkart24.in", 1)
        )

    val cartPricing: StateFlow<CartPricingSummary> = combine(
        cartItems,
        appliedCouponCode,
        selectedTip
    ) { items, couponCode, tip ->
        if (items.isEmpty()) {
            CartPricingSummary()
        } else {
            val itemCount = items.sumOf { it.quantity }
            val subtotal = items.sumOf { it.lineTotal }
            val totalMrp = items.sumOf { it.lineMrp }
            val mrpSavings = (totalMrp - subtotal).coerceAtLeast(0)
            val handlingFee = 5
            val baseDeliveryFee = if (subtotal >= 199) 0 else 25
            val freeDelRemaining = (199 - subtotal).coerceAtLeast(0)

            val validCoupon = couponCode?.let { code ->
                availableCoupons.firstOrNull {
                    it.code.equals(code, ignoreCase = true) && subtotal >= it.minOrder
                }
            }

            val finalDeliveryFee = if (validCoupon?.freeDeliveryOnly == true) 0 else baseDeliveryFee
            val deliverySavings = if (baseDeliveryFee > finalDeliveryFee) baseDeliveryFee else 0

            val couponDiscount = when {
                validCoupon == null -> 0
                validCoupon.flatDiscount > 0 -> validCoupon.flatDiscount
                validCoupon.percentDiscount > 0 -> {
                    val computed = (subtotal * validCoupon.percentDiscount) / 100
                    if (validCoupon.maxDiscount > 0) minOf(computed, validCoupon.maxDiscount) else computed
                }
                else -> 0
            }.coerceAtMost(subtotal)

            val grandTotal = (subtotal - couponDiscount + finalDeliveryFee + handlingFee + tip).coerceAtLeast(0)

            CartPricingSummary(
                itemCount = itemCount,
                subtotal = subtotal,
                totalMrp = totalMrp,
                mrpSavings = mrpSavings,
                deliveryFee = finalDeliveryFee,
                handlingFee = handlingFee,
                couponDiscount = couponDiscount,
                tipAmount = tip,
                grandTotal = grandTotal,
                freeDeliveryRemaining = freeDelRemaining,
                totalSavings = mrpSavings + couponDiscount + deliverySavings,
                appliedCoupon = validCoupon
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartPricingSummary())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _flashCountdownSec.value = if (_flashCountdownSec.value > 0) _flashCountdownSec.value - 1 else 7200L
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _isSearchOpen.value = false
        _currentTab.value = tab
    }

    fun selectHomeCategory(category: ProductCategory) {
        _selectedHomeCategory.value = category
    }

    fun openCategoryInExplorer(category: ProductCategory) {
        _selectedCatalogCategory.value = if (category == ProductCategory.ALL) ProductCategory.VEGETABLES else category
        _isSearchOpen.value = false
        _currentTab.value = MainTab.CATEGORIES
    }

    fun selectCatalogCategory(category: ProductCategory) {
        _selectedCatalogCategory.value = category
    }

    fun openSearch(initialQuery: String = "") {
        if (initialQuery.isNotEmpty()) _searchQuery.value = initialQuery
        _isSearchOpen.value = true
    }

    fun closeSearch() {
        _isSearchOpen.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchSort(sort: SortOption) {
        _searchSort.value = sort
    }

    fun updateSearchFilterTag(tag: String) {
        _searchFilterTag.value = tag
    }

    fun selectVariant(productId: String, variantIndex: Int) {
        _selectedVariants.value = _selectedVariants.value + (productId to variantIndex)
    }

    fun getVariantIndex(productId: String): Int = _selectedVariants.value[productId] ?: 0

    fun openProductDetail(product: GroceryProduct) {
        _activeProductDetail.value = product
    }

    fun closeProductDetail() {
        _activeProductDetail.value = null
    }

    fun openServiceBooking(service: HomeService) {
        _activeServiceToBook.value = service
    }

    fun closeServiceBooking() {
        _activeServiceToBook.value = null
    }

    fun setAddressSheetVisible(visible: Boolean) {
        _showAddressSheet.value = visible
    }

    fun setWishlistSheetVisible(visible: Boolean) {
        _showWishlistSheet.value = visible
    }

    fun updateCartItem(productId: String, variantLabel: String, delta: Int) {
        viewModelScope.launch {
            val current = cartItems.value.firstOrNull {
                it.product.id == productId && it.variant.label == variantLabel
            }?.quantity ?: 0
            repository.setCartQuantity(productId, variantLabel, current + delta)
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            val isWishlisted = wishlistIds.value.contains(productId)
            repository.toggleWishlist(productId, isWishlisted)
            _messages.tryEmit(if (isWishlisted) "Removed from Wishlist" else "Saved to Wishlist")
        }
    }

    fun rateProduct(productId: String, stars: Int) {
        viewModelScope.launch {
            repository.rateProduct(productId, stars)
            _messages.tryEmit("Thanks for rating $stars★!")
        }
    }

    fun applyCoupon(code: String) {
        val clean = code.trim().uppercase()
        val coupon = availableCoupons.firstOrNull { it.code.equals(clean, ignoreCase = true) }
        if (coupon == null) {
            _messages.tryEmit("Coupon '$clean' is not valid")
            return
        }
        val subtotal = cartItems.value.sumOf { it.lineTotal }
        if (subtotal < coupon.minOrder) {
            _appliedCouponCode.value = coupon.code
            _messages.tryEmit("Coupon ${coupon.code} saved! Add ₹${coupon.minOrder - subtotal} more to unlock.")
            return
        }
        _appliedCouponCode.value = coupon.code
        _messages.tryEmit("Coupon ${coupon.code} applied!")
    }

    fun removeCoupon() {
        _appliedCouponCode.value = null
        _messages.tryEmit("Coupon removed")
    }

    fun setTip(tip: Int) {
        _selectedTip.value = tip
    }

    fun setDeliveryInstruction(instruction: String) {
        _selectedInstruction.value = instruction
    }

    fun setPaymentMethod(method: String) {
        _selectedPaymentMethod.value = method
    }

    fun addAddress(
        label: String,
        recipientName: String,
        phone: String,
        houseAndStreet: String,
        landmark: String,
        cityAndPincode: String
    ) {
        viewModelScope.launch {
            repository.saveAddress(
                AddressEntity(
                    label = label.ifBlank { "Home" },
                    recipientName = recipientName.ifBlank { userProfile.value.fullName },
                    phone = phone.ifBlank { userProfile.value.phone },
                    houseAndStreet = houseAndStreet.trim(),
                    landmark = landmark.trim(),
                    cityAndPincode = cityAndPincode.trim().ifBlank { "Lucknow, Uttar Pradesh" }
                ),
                makeDefault = true
            )
            _messages.tryEmit("Delivery address saved & selected")
        }
    }

    fun selectAddress(id: Long) {
        viewModelScope.launch {
            repository.selectDefaultAddress(id)
            _showAddressSheet.value = false
            _messages.tryEmit("Delivery location updated")
        }
    }

    fun deleteAddress(id: Long) {
        viewModelScope.launch {
            repository.deleteAddress(id)
            _messages.tryEmit("Address deleted")
        }
    }

    fun placeOrder() {
        val currentItems = cartItems.value
        val pricing = cartPricing.value
        if (currentItems.isEmpty()) return

        val activeAddress = addresses.value.firstOrNull { it.isDefault } ?: addresses.value.firstOrNull()
        val addressText = activeAddress?.let {
            "${it.label} · ${it.houseAndStreet}, ${it.cityAndPincode}"
        } ?: "Home · Lucknow, Uttar Pradesh"

        val lineItems = currentItems.map {
            OrderLineItem(
                productId = it.product.id,
                productName = it.product.name,
                variantLabel = it.variant.label,
                quantity = it.quantity,
                unitPrice = it.variant.price,
                unitMrp = it.variant.mrp
            )
        }

        val orderNum = "QK24-${(100000..999999).random()}"
        viewModelScope.launch {
            val orderId = repository.placeOrder(
                OrderEntity(
                    orderNumber = orderNum,
                    serializedItems = QuickKartRepository.encodeLineItems(lineItems),
                    itemCount = pricing.itemCount,
                    subtotal = pricing.subtotal,
                    mrpSavings = pricing.mrpSavings,
                    couponCode = pricing.appliedCoupon?.code,
                    couponDiscount = pricing.couponDiscount,
                    deliveryFee = pricing.deliveryFee,
                    handlingFee = pricing.handlingFee,
                    tipAmount = pricing.tipAmount,
                    grandTotal = pricing.grandTotal,
                    paymentMethod = _selectedPaymentMethod.value,
                    addressSummary = addressText,
                    deliveryInstruction = _selectedInstruction.value,
                    statusStep = 0
                )
            )
            _appliedCouponCode.value = null
            _selectedTip.value = 0
            _currentTab.value = MainTab.ORDERS
            _messages.tryEmit("Order $orderNum placed! Arriving in 15 mins.")

            // Smooth automatic live delivery progression for realistic quick-commerce tracking
            launch {
                delay(6000L)
                repository.updateOrderStatus(orderId, 1)
                delay(8000L)
                repository.updateOrderStatus(orderId, 2)
            }
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        if (order.statusStep >= 3) return
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, order.statusStep + 1)
        }
    }

    fun reorderItems(order: OrderEntity) {
        val items = QuickKartRepository.decodeLineItems(order.serializedItems)
        if (items.isEmpty()) return
        viewModelScope.launch {
            items.forEach { item ->
                repository.setCartQuantity(item.productId, item.variantLabel, item.quantity)
            }
            _currentTab.value = MainTab.CART
            _messages.tryEmit("${items.size} item(s) added back to cart!")
        }
    }

    fun bookHomeService(
        service: HomeService,
        pkg: ServicePackage,
        dateLabel: String,
        timeSlot: String,
        notes: String
    ) {
        val activeAddress = addresses.value.firstOrNull { it.isDefault } ?: addresses.value.firstOrNull()
        val addressText = activeAddress?.let {
            "${it.label} · ${it.houseAndStreet}"
        } ?: "Home · Lucknow"

        val code = "SRV-${(10000..99999).random()}"
        viewModelScope.launch {
            repository.createServiceBooking(
                ServiceBookingEntity(
                    bookingCode = code,
                    serviceId = service.id,
                    serviceTitle = service.title,
                    packageTitle = pkg.title,
                    price = pkg.price,
                    scheduledDate = dateLabel,
                    timeSlot = timeSlot,
                    addressSummary = addressText,
                    notes = notes.trim(),
                    status = "Confirmed"
                )
            )
            _activeServiceToBook.value = null
            _currentTab.value = MainTab.ORDERS
            _messages.tryEmit("${service.title} booked ($code) for $dateLabel, $timeSlot")
        }
    }

    fun cancelServiceBooking(bookingId: Long) {
        viewModelScope.launch {
            repository.updateServiceBookingStatus(bookingId, "Cancelled")
            _messages.tryEmit("Service booking cancelled")
        }
    }

    fun updateUserProfile(fullName: String, phone: String, email: String) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.updateProfile(
                current.copy(
                    fullName = fullName.trim().ifBlank { current.fullName },
                    phone = phone.trim().ifBlank { current.phone },
                    email = email.trim().ifBlank { current.email }
                )
            )
            _messages.tryEmit("Profile updated")
        }
    }

    fun setDarkModePreference(pref: Int) {
        viewModelScope.launch {
            repository.updateProfile(userProfile.value.copy(darkModePreference = pref))
        }
    }
}
