package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.firebase.AddressDoc
import com.example.data.firebase.CouponDoc
import com.example.data.firebase.ProductDoc
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.ui.components.CrispProductCard
import com.example.ui.components.Floating3DSticker
import com.example.ui.components.ShimmerGlassOverlay
import com.example.ui.components.ThreeDCard
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.AdminIndigo
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun HomeScreen(
    products: List<ProductDoc>,
    coupons: List<CouponDoc>,
    homeServices: List<HomeService>,
    cartQuantities: Map<String, Int>,
    wishlistIds: Set<String>,
    selectedAddress: AddressDoc?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onOpenAddressSheet: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategory: (ProductCategory) -> Unit,
    onProductClick: (ProductDoc) -> Unit,
    onIncrementProduct: (ProductDoc) -> Unit,
    onDecrementProduct: (ProductDoc) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onServiceClick: (HomeService) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onQuickSeedCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val flashDeals = remember(products) { products.filter { it.flashDeal }.take(8) }
    val popularItems = remember(products) {
        val pop = products.filter { it.popular }
        if (pop.isNotEmpty()) pop else products.take(10)
    }
    val shopCategories = remember { ProductCategory.entries.filter { it != ProductCategory.ALL } }
    val pulseScale = rememberPulseScale(minScale = 0.96f, maxScale = 1.04f, durationMs = 1400)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. 3D Layered Top Header with Curved Depth Rim + Floating Search Capsule
        item(key = "top_header", contentType = "header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(Color(0xFF043B1B))
                    .padding(bottom = 5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(EmeraldDeep, EmeraldPrimary, Color(0xFF159947))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenAddressSheet)
                                .padding(vertical = 4.dp)
                                .testTag("address_selector_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Delivery Location",
                                        tint = Color(0xFFFFE066),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = Color(0xFFFFD54F),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = pulseScale
                                            scaleY = pulseScale
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bolt,
                                                contentDescription = null,
                                                tint = Color(0xFF1A1A1A),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "12 MIN EXPRESS",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.5.sp
                                                ),
                                                color = Color(0xFF1A1A1A)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedAddress?.let { "${it.label} · ${it.addressLine}" }
                                            ?: "Add your delivery address",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFF090E1A))
                                    .padding(bottom = 3.dp)
                            ) {
                                Surface(
                                    onClick = onOpenAdminPanel,
                                    color = AdminIndigo,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier.testTag("home_admin_switch_btn")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AdminPanelSettings,
                                            contentDescription = "Open Admin Panel",
                                            tint = Color(0xFF60A5FA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Admin",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 3D Recessed Search Bar with Bottom Depth Lip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF054B22))
                            .padding(bottom = 3.dp)
                    ) {
                        Surface(
                            onClick = onOpenSearch,
                            shape = RoundedCornerShape(15.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_search_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Search onions, milk, biryani, pizza, fruits…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Empty Store Bootstrap Card (only if Firestore catalog hasn't been seeded yet)
        if (products.isEmpty()) {
            item(key = "empty_catalog_banner", contentType = "empty_banner") {
                ThreeDCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Floating3DSticker(
                            drawableRes = R.drawable.stk_fresh_basket,
                            contentDescription = null,
                            modifier = Modifier.size(92.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isAdmin) "Store Catalog Ready to Launch" else "Fresh Stock Updating",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isAdmin) {
                                "Your Firebase database is connected! Tap below to publish 26 groceries & 3 promo coupons live instantly."
                            } else {
                                "Our store manager is stocking today's fresh harvest. Check back in a moment!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isAdmin) {
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onQuickSeedCatalog,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("home_seed_catalog_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isBusy) "Publishing to Firebase…" else "Publish 26 Products to Firebase Live",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. 3D Floating Perspective Hero Stage with Shimmer Glass & Levitating 3D Stickers
        item(key = "hero_promo", contentType = "hero") {
            ThreeDCard(
                onClick = { onOpenCategory(ProductCategory.VEGETABLES) },
                shape = RoundedCornerShape(24.dp),
                surfaceColor = Color(0xFF064E29),
                ledgeColor = Color(0xFF032D17),
                borderColor = Color(0xFF34D399).copy(alpha = 0.45f),
                depthDp = 7.dp,
                tiltDegrees = 4f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_hero_groceries_1797396418435),
                        contentDescription = "Fresh organic groceries banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xF0053B1D),
                                        Color(0xCC065F2D),
                                        Color(0x55064E29)
                                    )
                                )
                            )
                    )
                    // Subtle animated glass sheen across the 3D hero card
                    ShimmerGlassOverlay(
                        modifier = Modifier.matchParentSize(),
                        shimmerAlpha = 0.14f,
                        durationMs = 3600
                    )

                    // Floating 3D Basket Sticker on right with live 3D sway
                    Floating3DSticker(
                        drawableRes = R.drawable.stk_fresh_basket,
                        contentDescription = "3D fresh grocery basket",
                        floatAmplitudeDp = 6f,
                        swayDegrees = 8f,
                        durationMs = 2500,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(112.dp)
                    )

                    // Floating Mini 3D Delivery Scooter Badge
                    Floating3DSticker(
                        drawableRes = R.drawable.stk_15min_courier,
                        contentDescription = null,
                        floatAmplitudeDp = 4f,
                        swayDegrees = 6f,
                        durationMs = 2100,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 92.dp, bottom = 8.dp)
                            .size(46.dp)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.64f)
                    ) {
                        Surface(
                            color = Color(0xFFFFD54F),
                            shadowElevation = 3.dp,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CASH ON DELIVERY · 12 MINS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color(0xFF1A1A1A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Farm-Fresh 3D Superstore",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = coupons.firstOrNull()?.let { "Use ${it.code} · ${it.title}" }
                                ?: "Zero delivery fee above ₹199",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = Color.White,
                            shadowElevation = 4.dp,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Shop Now",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldDeep
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. 3D Tactile Category Cubes
        item(key = "category_header", contentType = "section_header") {
            SectionHeaderRow(
                title = "Shop by Category",
                badgeText = "3D AISLES",
                actionLabel = "See All",
                onAction = { onOpenCategory(ProductCategory.ALL) }
            )
        }

        item(key = "category_strip", contentType = "category_strip") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shopCategories, key = { it.name }) { cat ->
                    Category3DCube(
                        category = cat,
                        onClick = { onOpenCategory(cat) }
                    )
                }
            }
        }

        // 5. 3D Floating Coupon Tickets
        if (coupons.isNotEmpty()) {
            item(key = "coupons_strip", contentType = "coupons") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(coupons, key = { it.id }) { coupon ->
                        ThreeDCard(
                            shape = RoundedCornerShape(16.dp),
                            surfaceColor = extras.saffronSoft,
                            ledgeColor = extras.saffron.copy(alpha = 0.4f),
                            borderColor = extras.saffron.copy(alpha = 0.45f),
                            depthDp = 4.dp,
                            modifier = Modifier.width(240.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.stk_coupon_discount),
                                    contentDescription = null,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${coupon.code} · ${coupon.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = extras.onSaffronSoft,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = coupon.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.onSaffronSoft.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Lightning Deals 3D Showcase Row
        if (flashDeals.isNotEmpty()) {
            item(key = "flash_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Lightning Deals",
                    badgeText = "HOT",
                    actionLabel = "View All",
                    onAction = { onOpenCategory(ProductCategory.ALL) }
                )
            }
            item(key = "flash_row", contentType = "product_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flashDeals, key = { it.id }, contentType = { "product_card" }) { prod ->
                        CrispProductCard(
                            product = prod,
                            quantityInCart = cartQuantities[prod.id] ?: 0,
                            isWishlisted = prod.id in wishlistIds,
                            onCardClick = { onProductClick(prod) },
                            onIncrement = { onIncrementProduct(prod) },
                            onDecrement = { onDecrementProduct(prod) },
                            onToggleWishlist = { onToggleWishlist(prod.id) },
                            modifier = Modifier.width(168.dp)
                        )
                    }
                }
            }
        }

        // 7. Popular Bestsellers 2-Column 3D Grid
        if (popularItems.isNotEmpty()) {
            item(key = "popular_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Daily Bestsellers",
                    badgeText = "TOP RATED",
                    actionLabel = "All Items",
                    onAction = { onOpenCategory(ProductCategory.ALL) }
                )
            }
            val rows = popularItems.chunked(2)
            items(
                items = rows,
                key = { pair -> pair.joinToString("_") { it.id } },
                contentType = { "product_pair" }
            ) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { prod ->
                        CrispProductCard(
                            product = prod,
                            quantityInCart = cartQuantities[prod.id] ?: 0,
                            isWishlisted = prod.id in wishlistIds,
                            onCardClick = { onProductClick(prod) },
                            onIncrement = { onIncrementProduct(prod) },
                            onDecrement = { onDecrementProduct(prod) },
                            onToggleWishlist = { onToggleWishlist(prod.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // 8. Verified 3D Doorstep Services
        item(key = "services_header", contentType = "section_header") {
            SectionHeaderRow(
                title = "Doorstep Services",
                badgeText = "SAME DAY",
                actionLabel = null,
                onAction = {}
            )
        }

        val serviceRows = homeServices.chunked(2)
        items(
            items = serviceRows,
            key = { pair -> pair.joinToString("_") { it.id } },
            contentType = { "service_pair" }
        ) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { svc ->
                    HomeService3DCard(
                        service = svc,
                        onClick = { onServiceClick(svc) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    badgeText: String? = null,
    actionLabel: String?,
    onAction: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (badgeText != null) {
                Surface(
                    color = extras.coralBadge.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                        color = extras.coralBadge,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (actionLabel != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun Category3DCube(
    category: ProductCategory,
    onClick: () -> Unit
) {
    val iconRes = when (category) {
        ProductCategory.VEGETABLES -> R.drawable.stk_veggie_basket
        ProductCategory.FRUITS -> R.drawable.stk_fresh_basket
        ProductCategory.DAIRY -> R.drawable.stk_shop_storefront
        ProductCategory.GROCERY -> R.drawable.stk_shopping_cart
        ProductCategory.FOOD_ZONE -> R.drawable.stk_express_delivery
        ProductCategory.BAKERY -> R.drawable.stk_reward_gift
        ProductCategory.BEVERAGES -> R.drawable.stk_15min_courier
        else -> R.drawable.stk_secure_payment
    }
    val tintBg = when (category) {
        ProductCategory.VEGETABLES -> Color(0xFFECFDF5)
        ProductCategory.FRUITS -> Color(0xFFFFF7ED)
        ProductCategory.DAIRY -> Color(0xFFEFF6FF)
        ProductCategory.GROCERY -> Color(0xFFFEFCE8)
        ProductCategory.FOOD_ZONE -> Color(0xFFFEF2F2)
        ProductCategory.BAKERY -> Color(0xFFFDF4FF)
        ProductCategory.BEVERAGES -> Color(0xFFECFEFF)
        else -> Color(0xFFF3F4F6)
    }
    val ledgeTint = when (category) {
        ProductCategory.VEGETABLES -> Color(0xFFA7F3D0)
        ProductCategory.FRUITS -> Color(0xFFFED7AA)
        ProductCategory.DAIRY -> Color(0xFFBFDBFE)
        ProductCategory.GROCERY -> Color(0xFFFDE68A)
        ProductCategory.FOOD_ZONE -> Color(0xFFFECACA)
        ProductCategory.BAKERY -> Color(0xFFF5D0FE)
        ProductCategory.BEVERAGES -> Color(0xFFA5F3FC)
        else -> Color(0xFFD1D5DB)
    }

    ThreeDCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        surfaceColor = tintBg,
        ledgeColor = ledgeTint,
        borderColor = ledgeTint,
        depthDp = 4.dp,
        tiltDegrees = 7f,
        modifier = Modifier
            .width(92.dp)
            .testTag("cat_chip_${category.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .offset(y = 2.dp)
                        .width(38.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.12f))
                )
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = category.shortTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeService3DCard(
    service: HomeService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val icon = when (service.id) {
        "svc_barber" -> Icons.Filled.ContentCut
        "svc_beautician" -> Icons.Filled.Spa
        "svc_mobile" -> Icons.Filled.PhoneAndroid
        else -> Icons.Filled.Build
    }
    ThreeDCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        surfaceColor = MaterialTheme.colorScheme.surface,
        ledgeColor = MaterialTheme.colorScheme.outlineVariant,
        depthDp = 4.dp,
        tiltDegrees = 5f,
        modifier = modifier.testTag("service_card_${service.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = extras.starAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${service.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = service.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "From ₹${service.startingPrice}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 2.dp,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Book",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
