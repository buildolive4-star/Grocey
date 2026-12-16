package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.QuickKartViewModel
import com.example.ui.components.AddressManagerSheet
import com.example.ui.components.ProductDetailSheet
import com.example.ui.components.ProvideSpatial4D
import com.example.ui.components.ServiceBookingSheet
import com.example.ui.components.WishlistSheet
import com.example.ui.components.glossyShimmerSweep
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.LocalQuickKartExtras
import com.example.ui.theme.QuickKartTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickKartApp()
        }
    }
}

@Composable
fun QuickKartApp(viewModel: QuickKartViewModel = viewModel()) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (profile.darkModePreference) {
        1 -> false
        2 -> true
        else -> systemDark
    }

    QuickKartTheme(darkTheme = darkTheme) {
        ProvideSpatial4D {
        val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
        val selectedHomeCategory by viewModel.selectedHomeCategory.collectAsStateWithLifecycle()
        val selectedCatalogCategory by viewModel.selectedCatalogCategory.collectAsStateWithLifecycle()
        val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val searchSort by viewModel.searchSort.collectAsStateWithLifecycle()
        val searchFilter by viewModel.searchFilterTag.collectAsStateWithLifecycle()
        val selectedVariants by viewModel.selectedVariants.collectAsStateWithLifecycle()

        val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
        val pricing by viewModel.cartPricing.collectAsStateWithLifecycle()
        val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
        val addresses by viewModel.addresses.collectAsStateWithLifecycle()
        val orders by viewModel.orders.collectAsStateWithLifecycle()
        val serviceBookings by viewModel.serviceBookings.collectAsStateWithLifecycle()
        val userRatings by viewModel.userRatings.collectAsStateWithLifecycle()
        val flashCountdown by viewModel.flashCountdownSec.collectAsStateWithLifecycle()

        val selectedTip by viewModel.selectedTip.collectAsStateWithLifecycle()
        val selectedInstruction by viewModel.selectedInstruction.collectAsStateWithLifecycle()
        val selectedPayment by viewModel.selectedPaymentMethod.collectAsStateWithLifecycle()

        val activeProductDetail by viewModel.activeProductDetail.collectAsStateWithLifecycle()
        val activeServiceToBook by viewModel.activeServiceToBook.collectAsStateWithLifecycle()
        val showAddressSheet by viewModel.showAddressSheet.collectAsStateWithLifecycle()
        val showWishlistSheet by viewModel.showWishlistSheet.collectAsStateWithLifecycle()

        val activeAddress = remember(addresses) {
            addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
        }

        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            viewModel.messages.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

        // Back button returns to Home from secondary tabs
        BackHandler(enabled = !isSearchOpen && currentTab != MainTab.HOME) {
            viewModel.selectTab(MainTab.HOME)
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isSearchOpen) {
                    Column {
                        // Floating Blinkit-style Live Cart Pill when items exist and user isn't on Cart tab
                        AnimatedVisibility(
                            visible = pricing.itemCount > 0 && currentTab != MainTab.CART,
                            enter = slideInVertically { it },
                            exit = slideOutVertically { it }
                        ) {
                            FloatingCartStrip(
                                itemCount = pricing.itemCount,
                                grandTotal = pricing.grandTotal,
                                totalSavings = pricing.totalSavings,
                                onViewCart = { viewModel.selectTab(MainTab.CART) }
                            )
                        }

                        QuickKartBottomBar(
                            currentTab = currentTab,
                            cartCount = pricing.itemCount,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (isSearchOpen) {
                    SearchScreen(
                        query = searchQuery,
                        sortOption = searchSort,
                        filterTag = searchFilter,
                        products = viewModel.allProducts,
                        services = viewModel.allServices,
                        selectedVariants = selectedVariants,
                        cartItems = cartItems,
                        wishlistIds = wishlistIds,
                        userRatings = userRatings,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSortChange = viewModel::updateSearchSort,
                        onFilterChange = viewModel::updateSearchFilterTag,
                        onSelectVariant = viewModel::selectVariant,
                        onUpdateCart = viewModel::updateCartItem,
                        onToggleWishlist = viewModel::toggleWishlist,
                        onProductClick = viewModel::openProductDetail,
                        onBookService = viewModel::openServiceBooking,
                        onBack = viewModel::closeSearch
                    )
                } else {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(220),
                        label = "tab_crossfade"
                    ) { activeTab ->
                        when (activeTab) {
                            MainTab.HOME -> HomeScreen(
                            products = viewModel.allProducts,
                            services = viewModel.allServices,
                            selectedCategory = selectedHomeCategory,
                            selectedVariants = selectedVariants,
                            cartItems = cartItems,
                            wishlistIds = wishlistIds,
                            userRatings = userRatings,
                            activeAddress = activeAddress,
                            flashCountdownSec = flashCountdown,
                            onSelectCategory = viewModel::selectHomeCategory,
                            onOpenCategoryExplorer = viewModel::openCategoryInExplorer,
                            onSelectVariant = viewModel::selectVariant,
                            onUpdateCart = viewModel::updateCartItem,
                            onToggleWishlist = viewModel::toggleWishlist,
                            onProductClick = viewModel::openProductDetail,
                            onBookService = viewModel::openServiceBooking,
                            onOpenSearch = { viewModel.openSearch() },
                            onOpenAddressSheet = { viewModel.setAddressSheetVisible(true) },
                            onOpenWishlistSheet = { viewModel.setWishlistSheetVisible(true) },
                            onApplyCoupon = viewModel::applyCoupon,
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )

                        MainTab.CATEGORIES -> CategoriesScreen(
                            products = viewModel.allProducts,
                            selectedCategory = selectedCatalogCategory,
                            selectedVariants = selectedVariants,
                            cartItems = cartItems,
                            wishlistIds = wishlistIds,
                            userRatings = userRatings,
                            onSelectCategory = viewModel::selectCatalogCategory,
                            onSelectVariant = viewModel::selectVariant,
                            onUpdateCart = viewModel::updateCartItem,
                            onToggleWishlist = viewModel::toggleWishlist,
                            onProductClick = viewModel::openProductDetail,
                            onOpenSearch = { viewModel.openSearch() }
                        )

                        MainTab.ORDERS -> OrdersScreen(
                            orders = orders,
                            serviceBookings = serviceBookings,
                            onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                            onReorder = viewModel::reorderItems,
                            onCancelServiceBooking = viewModel::cancelServiceBooking,
                            onStartShopping = { viewModel.selectTab(MainTab.HOME) }
                        )

                        MainTab.CART -> CartScreen(
                            cartItems = cartItems,
                            pricing = pricing,
                            coupons = viewModel.availableCoupons,
                            quickAddSuggestions = viewModel.allProducts.filter { it.isPopular }.take(6),
                            activeAddress = activeAddress,
                            selectedTip = selectedTip,
                            selectedInstruction = selectedInstruction,
                            selectedPaymentMethod = selectedPayment,
                            onUpdateCart = viewModel::updateCartItem,
                            onApplyCoupon = viewModel::applyCoupon,
                            onRemoveCoupon = viewModel::removeCoupon,
                            onSelectTip = viewModel::setTip,
                            onSelectInstruction = viewModel::setDeliveryInstruction,
                            onSelectPayment = viewModel::setPaymentMethod,
                            onChangeAddress = { viewModel.setAddressSheetVisible(true) },
                            onPlaceOrder = viewModel::placeOrder,
                            onStartShopping = { viewModel.selectTab(MainTab.HOME) }
                        )

                        MainTab.ACCOUNT -> AccountScreen(
                            profile = profile,
                            orders = orders,
                            wishlistCount = wishlistIds.size,
                            addressCount = addresses.size,
                            onUpdateProfile = viewModel::updateUserProfile,
                            onSetDarkMode = viewModel::setDarkModePreference,
                            onOpenAddresses = { viewModel.setAddressSheetVisible(true) },
                            onOpenWishlist = { viewModel.setWishlistSheetVisible(true) },
                            onApplyCoupon = viewModel::applyCoupon,
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        }
                    }
                }
            }
        }

        // Modal Bottom Sheets
        activeProductDetail?.let { product ->
            val vIdx = selectedVariants[product.id] ?: 0
            val variant = product.variants[vIdx.coerceIn(0, product.variants.lastIndex)]
            val qty = cartItems.firstOrNull { it.product.id == product.id && it.variant.label == variant.label }?.quantity ?: 0
            ProductDetailSheet(
                product = product,
                selectedVariantIndex = vIdx,
                cartQuantity = qty,
                isWishlisted = wishlistIds.contains(product.id),
                userRating = userRatings[product.id],
                onSelectVariant = { viewModel.selectVariant(product.id, it) },
                onAddOrIncrement = { viewModel.updateCartItem(product.id, variant.label, 1) },
                onDecrement = { viewModel.updateCartItem(product.id, variant.label, -1) },
                onToggleWishlist = { viewModel.toggleWishlist(product.id) },
                onRateProduct = { stars -> viewModel.rateProduct(product.id, stars) },
                onDismiss = viewModel::closeProductDetail
            )
        }

        activeServiceToBook?.let { svc ->
            ServiceBookingSheet(
                service = svc,
                onConfirmBooking = { pkg, date, slot, notes ->
                    viewModel.bookHomeService(svc, pkg, date, slot, notes)
                },
                onDismiss = viewModel::closeServiceBooking
            )
        }

        if (showAddressSheet) {
            AddressManagerSheet(
                addresses = addresses,
                onSelectAddress = viewModel::selectAddress,
                onDeleteAddress = viewModel::deleteAddress,
                onAddAddress = viewModel::addAddress,
                onDismiss = { viewModel.setAddressSheetVisible(false) }
            )
        }

        if (showWishlistSheet) {
            val savedProducts = remember(wishlistIds) {
                viewModel.allProducts.filter { wishlistIds.contains(it.id) }
            }
            WishlistSheet(
                wishlistedProducts = savedProducts,
                onAddToCart = { prod ->
                    viewModel.updateCartItem(prod.id, prod.variants.first().label, 1)
                },
                onRemoveWishlist = viewModel::toggleWishlist,
                onDismiss = { viewModel.setWishlistSheetVisible(false) }
            )
        }
        }
    }
}

@Composable
private fun FloatingCartStrip(
    itemCount: Int,
    grandTotal: Int,
    totalSavings: Int,
    onViewCart: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = extras.headerTop.copy(alpha = 0.5f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(listOf(extras.headerTop, extras.headerMid, extras.headerBottom))
            )
            .glossyShimmerSweep(durationMillis = 2800, shimmerAlpha = 0.25f)
            .clickable(onClick = onViewCart)
            .testTag("floating_cart_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "$itemCount item${if (itemCount > 1) "s" else ""} · ₹$grandTotal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                if (totalSavings > 0) {
                    Text(
                        text = "You save ₹$totalSavings · 12-18 min delivery",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "View Cart",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open cart",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickKartBottomBar(
    currentTab: MainTab,
    cartCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    val extras = LocalQuickKartExtras.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        val navItems = listOf(
            Triple(MainTab.HOME, "Home", Icons.Filled.Home to Icons.Outlined.Home),
            Triple(MainTab.CATEGORIES, "Categories", Icons.Filled.GridView to Icons.Outlined.GridView),
            Triple(MainTab.ORDERS, "Orders", Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong),
            Triple(MainTab.CART, "Cart", Icons.Filled.ShoppingCart to Icons.Outlined.ShoppingCart),
            Triple(MainTab.ACCOUNT, "Account", Icons.Filled.Person to Icons.Outlined.Person)
        )

        navItems.forEach { (tab, label, icons) ->
            val selected = currentTab == tab
            val iconScale by animateFloatAsState(
                targetValue = if (selected) 1.18f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "nav_scale_${tab.name}"
            )
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = {
                    val iconMod = Modifier.graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    if (tab == MainTab.CART && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = extras.coralBadge, contentColor = Color.White) {
                                    Text(if (cartCount > 99) "99+" else cartCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = label,
                                modifier = iconMod
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) icons.first else icons.second,
                            contentDescription = label,
                            modifier = iconMod
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
