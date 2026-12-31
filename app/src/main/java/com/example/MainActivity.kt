package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.GoogleAuthManager
import com.example.data.firebase.ProductDoc
import com.example.data.firebase.QuickKartFirestoreRepository
import com.example.data.firebase.authStateFlow
import com.example.data.model.HomeService
import com.example.ui.AppPanelMode
import com.example.ui.CartSummary
import com.example.ui.QuickKartViewModel
import com.example.ui.UserTab
import com.example.ui.components.AddressManagerBottomSheet
import com.example.ui.components.ProductDetailBottomSheet
import com.example.ui.components.ServiceBookingBottomSheet
import com.example.ui.components.ThreeDCard
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.QuickKartTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickKartTheme {
                QuickKartRoot()
            }
        }
    }
}

@Composable
internal fun QuickKartRoot(launchAdminDirectly: Boolean = false) {
    val auth = remember { FirebaseAuth.getInstance() }
    val currentUser by remember { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    if (currentUser == null) {
        AuthScreen(isAdminLaunch = launchAdminDirectly)
    } else {
        key(currentUser!!.uid) {
            AuthenticatedQuickKartApp(
                user = currentUser!!,
                launchAdminDirectly = launchAdminDirectly
            )
        }
    }
}

@Composable
private fun AuthenticatedQuickKartApp(
    user: FirebaseUser,
    launchAdminDirectly: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appRole = BuildConfig.APP_ROLE
    val isUserOnlyBuild = appRole == "USER"
    val isAdminOnlyBuild = appRole == "ADMIN"
    val isAdminWindow = isAdminOnlyBuild || launchAdminDirectly
    val canSwitchBetweenTasks = appRole == "BOTH"

    val repository = remember(context.applicationContext) {
        QuickKartFirestoreRepository.create(context.applicationContext)
    }
    val vm: QuickKartViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer { QuickKartViewModel(repository = repository, user = user) }
        }
    )

    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val panelMode by vm.panelMode.collectAsStateWithLifecycle()
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val adminTab by vm.adminTab.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val products by vm.activeProducts.collectAsStateWithLifecycle()
    val coupons by vm.activeCoupons.collectAsStateWithLifecycle()
    val cartSummary by vm.cartSummary.collectAsStateWithLifecycle()
    val cartQuantities by vm.cartQuantityMap.collectAsStateWithLifecycle()
    val wishlistIds by vm.wishlistIds.collectAsStateWithLifecycle()
    val addresses by vm.addresses.collectAsStateWithLifecycle()
    val selectedAddress by vm.selectedAddress.collectAsStateWithLifecycle()
    val userOrders by vm.userOrders.collectAsStateWithLifecycle()
    val userBookings by vm.userServiceBookings.collectAsStateWithLifecycle()

    val adminProducts by vm.adminProducts.collectAsStateWithLifecycle()
    val adminOrders by vm.adminOrders.collectAsStateWithLifecycle()
    val adminBookings by vm.adminServiceBookings.collectAsStateWithLifecycle()
    val adminCoupons by vm.adminCoupons.collectAsStateWithLifecycle()
    val adminMetrics by vm.adminMetrics.collectAsStateWithLifecycle()

    var showSearchOverlay by remember { mutableStateOf(false) }
    var detailProduct by remember { mutableStateOf<ProductDoc?>(null) }
    var bookingService by remember { mutableStateOf<HomeService?>(null) }
    var showAddressSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    // Dedicated Admin window (AdminActivity icon or standalone Admin APK): gate strictly on verified admin
    if (isAdminWindow) {
        if (!isAdmin) {
            Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { pad ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad)
                        .padding(28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Admin Account Required",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Signed in as ${vm.userEmail}.\nPlease sign in with an authorized KPM Fresh Mart Admin Google account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { scope.launch { GoogleAuthManager.signOut(context) } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("Switch Google Account", fontWeight = FontWeight.Bold)
                    }
                    if (canSwitchBetweenTasks) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(context, MainActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Open KPM Fresh Mart App", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            return
        }

        AdminPanelScreen(
            adminEmail = vm.userEmail,
            activeTab = adminTab,
            metrics = adminMetrics,
            products = adminProducts,
            orders = adminOrders,
            serviceBookings = adminBookings,
            coupons = adminCoupons,
            isBusy = isBusy,
            canSwitchToUserMode = canSwitchBetweenTasks,
            snackbarHostState = snackbarHostState,
            onSelectTab = vm::selectAdminTab,
            onSwitchToUserMode = {
                if (canSwitchBetweenTasks) {
                    context.startActivity(
                        Intent(context, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                }
            },
            onSignOut = { scope.launch { GoogleAuthManager.signOut(context) } },
            onSeedCatalog = vm::adminSeedCatalog,
            onSaveProduct = vm::adminSaveProduct,
            onToggleProductActive = vm::adminToggleProductActive,
            onAdjustStock = vm::adminAdjustStock,
            onDeleteProduct = vm::adminDeleteProduct,
            onUpdateOrderStatus = vm::adminUpdateOrderStatus,
            onAssignDeliveryPartner = vm::adminAssignDeliveryPartner,
            onMarkCodDelivered = vm::adminMarkCodDelivered,
            onUpdateServiceStatus = vm::adminUpdateServiceStatus,
            onSaveCoupon = vm::adminSaveCoupon,
            onToggleCoupon = vm::adminToggleCoupon,
            onDeleteCoupon = vm::adminDeleteCoupon
        )
        return
    }

    // Fallback in-window admin panel if switched via state inside MainActivity
    if (!isUserOnlyBuild && panelMode == AppPanelMode.ADMIN && isAdmin) {
        AdminPanelScreen(
            adminEmail = vm.userEmail,
            activeTab = adminTab,
            metrics = adminMetrics,
            products = adminProducts,
            orders = adminOrders,
            serviceBookings = adminBookings,
            coupons = adminCoupons,
            isBusy = isBusy,
            canSwitchToUserMode = true,
            snackbarHostState = snackbarHostState,
            onSelectTab = vm::selectAdminTab,
            onSwitchToUserMode = { vm.switchPanelMode(AppPanelMode.USER) },
            onSignOut = { scope.launch { GoogleAuthManager.signOut(context) } },
            onSeedCatalog = vm::adminSeedCatalog,
            onSaveProduct = vm::adminSaveProduct,
            onToggleProductActive = vm::adminToggleProductActive,
            onAdjustStock = vm::adminAdjustStock,
            onDeleteProduct = vm::adminDeleteProduct,
            onUpdateOrderStatus = vm::adminUpdateOrderStatus,
            onAssignDeliveryPartner = vm::adminAssignDeliveryPartner,
            onMarkCodDelivered = vm::adminMarkCodDelivered,
            onUpdateServiceStatus = vm::adminUpdateServiceStatus,
            onSaveCoupon = vm::adminSaveCoupon,
            onToggleCoupon = vm::adminToggleCoupon,
            onDeleteCoupon = vm::adminDeleteCoupon
        )
        return
    }

    val showAdminShortcuts = !isUserOnlyBuild && isAdmin
    val openAdminWindow: () -> Unit = {
        if (canSwitchBetweenTasks) {
            context.startActivity(
                Intent(context, AdminActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } else {
            vm.switchPanelMode(AppPanelMode.ADMIN)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!showSearchOverlay) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentTab == UserTab.HOME,
                        onClick = { vm.selectUserTab(UserTab.HOME) },
                        icon = {
                            Icon(
                                if (currentTab == UserTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentTab == UserTab.CATEGORIES,
                        onClick = { vm.selectUserTab(UserTab.CATEGORIES) },
                        icon = {
                            Icon(
                                if (currentTab == UserTab.CATEGORIES) Icons.Filled.GridView else Icons.Outlined.GridView,
                                contentDescription = "Categories"
                            )
                        },
                        label = { Text("Aisles") }
                    )
                    NavigationBarItem(
                        selected = currentTab == UserTab.ORDERS,
                        onClick = { vm.selectUserTab(UserTab.ORDERS) },
                        icon = {
                            Icon(
                                if (currentTab == UserTab.ORDERS) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                                contentDescription = "Orders"
                            )
                        },
                        label = { Text("Orders") }
                    )
                    NavigationBarItem(
                        selected = currentTab == UserTab.CART,
                        onClick = { vm.selectUserTab(UserTab.CART) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (cartSummary.totalItemCount > 0) {
                                        Badge { Text("${cartSummary.totalItemCount}") }
                                    }
                                }
                            ) {
                                Icon(
                                    if (currentTab == UserTab.CART) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                                    contentDescription = "Cart"
                                )
                            }
                        },
                        label = { Text("Cart") }
                    )
                    NavigationBarItem(
                        selected = currentTab == UserTab.ACCOUNT,
                        onClick = { vm.selectUserTab(UserTab.ACCOUNT) },
                        icon = {
                            Icon(
                                if (currentTab == UserTab.ACCOUNT) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Account"
                            )
                        },
                        label = { Text("Account") }
                    )
                }
            }
        }
    ) { innerPadding ->
        val showFloatingCart = cartSummary.totalItemCount > 0 &&
            (showSearchOverlay || currentTab == UserTab.HOME || currentTab == UserTab.CATEGORIES)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showSearchOverlay) {
                SearchScreen(
                    query = searchQuery,
                    products = products,
                    cartQuantities = cartQuantities,
                    wishlistIds = wishlistIds,
                    onQueryChange = vm::updateSearchQuery,
                    onProductClick = { detailProduct = it },
                    onIncrementProduct = vm::incrementProduct,
                    onDecrementProduct = vm::decrementProduct,
                    onToggleWishlist = vm::toggleWishlist,
                    onBack = { showSearchOverlay = false },
                    hasFloatingCart = showFloatingCart
                )
            } else {
                when (currentTab) {
                    UserTab.HOME -> HomeScreen(
                        products = products,
                        coupons = coupons,
                        homeServices = vm.homeServices,
                        cartQuantities = cartQuantities,
                        wishlistIds = wishlistIds,
                        selectedAddress = selectedAddress,
                        isAdmin = showAdminShortcuts,
                        isBusy = isBusy,
                        onOpenAddressSheet = { showAddressSheet = true },
                        onOpenSearch = { showSearchOverlay = true },
                        onOpenCategory = vm::openCategoryInShop,
                        onProductClick = { detailProduct = it },
                        onIncrementProduct = vm::incrementProduct,
                        onDecrementProduct = vm::decrementProduct,
                        onToggleWishlist = vm::toggleWishlist,
                        onServiceClick = { bookingService = it },
                        onOpenAdminPanel = openAdminWindow,
                        onQuickSeedCatalog = vm::adminSeedCatalog,
                        hasFloatingCart = showFloatingCart
                    )
                    UserTab.CATEGORIES -> CategoriesScreen(
                        products = products,
                        selectedCategory = selectedCategory,
                        cartQuantities = cartQuantities,
                        wishlistIds = wishlistIds,
                        onSelectCategory = vm::selectCategory,
                        onProductClick = { detailProduct = it },
                        onIncrementProduct = vm::incrementProduct,
                        onDecrementProduct = vm::decrementProduct,
                        onToggleWishlist = vm::toggleWishlist,
                        hasFloatingCart = showFloatingCart
                    )
                    UserTab.ORDERS -> OrdersScreen(
                        orders = userOrders,
                        bookings = userBookings,
                        onCancelOrder = vm::cancelOwnOrder,
                        onCancelBooking = vm::cancelOwnServiceBooking
                    )
                    UserTab.CART -> CartScreen(
                        cartSummary = cartSummary,
                        coupons = coupons,
                        selectedAddress = selectedAddress,
                        defaultCustomerName = vm.displayName,
                        isBusy = isBusy,
                        onUpdateQuantity = vm::updateCartItemQty,
                        onApplyCoupon = vm::applyCoupon,
                        onRemoveCoupon = vm::removeCoupon,
                        onOpenAddressSheet = { showAddressSheet = true },
                        onPlaceOrder = { checkoutData ->
                            vm.placeOrder(checkoutData) {}
                        },
                        onStartShopping = { vm.selectUserTab(UserTab.HOME) }
                    )
                    UserTab.ACCOUNT -> AccountScreen(
                        displayName = vm.displayName,
                        email = vm.userEmail,
                        isAdmin = showAdminShortcuts,
                        ordersCount = userOrders.size,
                        wishlistCount = wishlistIds.size,
                        addressesCount = addresses.size,
                        onOpenAddresses = { showAddressSheet = true },
                        onOpenOrders = { vm.selectUserTab(UserTab.ORDERS) },
                        onOpenAdminPanel = openAdminWindow,
                        onSignOut = {
                            scope.launch {
                                GoogleAuthManager.signOut(context)
                            }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showFloatingCart,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                FloatingMiniCartBar(
                    cartSummary = cartSummary,
                    onViewCart = {
                        showSearchOverlay = false
                        vm.selectUserTab(UserTab.CART)
                    }
                )
            }
        }
    }

    detailProduct?.let { prod ->
        ProductDetailBottomSheet(
            product = prod,
            quantityInCart = cartQuantities[prod.id] ?: 0,
            onIncrement = { vm.incrementProduct(prod) },
            onDecrement = { vm.decrementProduct(prod) },
            onDismiss = { detailProduct = null }
        )
    }

    bookingService?.let { svc ->
        ServiceBookingBottomSheet(
            service = svc,
            onBook = { pkg, slot ->
                vm.bookHomeService(svc, pkg, slot) {
                    bookingService = null
                }
            },
            onDismiss = { bookingService = null }
        )
    }

    if (showAddressSheet) {
        AddressManagerBottomSheet(
            addresses = addresses,
            onSelectAddress = vm::selectAddress,
            onAddAddress = vm::addAddress,
            onDismiss = { showAddressSheet = false }
        )
    }
}

@Composable
private fun FloatingMiniCartBar(
    cartSummary: CartSummary,
    onViewCart: () -> Unit
) {
    val itemWord = if (cartSummary.totalItemCount == 1) "1 Item" else "${cartSummary.totalItemCount} Items"
    ThreeDCard(
        onClick = onViewCart,
        shape = RoundedCornerShape(18.dp),
        surfaceColor = EmeraldPrimary,
        ledgeColor = EmeraldDeep,
        borderColor = Color.White.copy(alpha = 0.25f),
        depthDp = 5.dp,
        tiltDegrees = 3f,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .testTag("floating_mini_cart_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.20f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = "Grocery Cart",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$itemWord · ₹${cartSummary.grandTotal}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subHint = when {
                        cartSummary.productSavings > 0 -> "Saving ₹${cartSummary.productSavings} on groceries · COD"
                        cartSummary.freeDeliveryRemaining == 0 -> "Free Express Delivery unlocked"
                        else -> "Add ₹${cartSummary.freeDeliveryRemaining} more for free delivery"
                    }
                    Text(
                        text = subHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD1FAE5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 2.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "View Cart",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldDeep,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

