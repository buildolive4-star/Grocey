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
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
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

private enum class HomeGroceryFilter(val label: String) {
    ALL("All Picks"),
    ORGANIC("Organic"),
    UNDER_99("Under ₹99"),
    FLASH("Flash Deals")
}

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
    hasFloatingCart: Boolean = false,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    var selectedFilter by remember { mutableStateOf(HomeGroceryFilter.ALL) }

    val under99Deals = remember(products) {
        products.filter { it.priceInt <= 99 }.take(10)
    }
    val kitchenStaples = remember(products) {
        products.filter {
            it.categoryEnum == ProductCategory.GROCERY || it.categoryEnum == ProductCategory.DAIRY
        }.take(10)
    }
    val filteredPicks = remember(products, selectedFilter) {
        when (selectedFilter) {
            HomeGroceryFilter.ALL -> {
                val pop = products.filter { it.popular }
                if (pop.isNotEmpty()) pop else products.take(12)
            }
            HomeGroceryFilter.ORGANIC -> products.filter { it.organic }
            HomeGroceryFilter.UNDER_99 -> products.filter { it.priceInt <= 99 }
            HomeGroceryFilter.FLASH -> products.filter { it.flashDeal }
        }
    }

    val shopCategories = remember { ProductCategory.entries.filter { it != ProductCategory.ALL } }
    val aisleRows = remember(shopCategories) { shopCategories.chunked(4) }
    val pulseScale = rememberPulseScale(minScale = 0.96f, maxScale = 1.04f, durationMs = 1400)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = if (hasFloatingCart) 96.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Supermarket Fresh Top Header + 12 MIN GROCERY Pill + Search Bar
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
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenAddressSheet)
                                .padding(vertical = 4.dp)
                                .testTag("address_selector_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.Black,
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, Color(0xFF60A5FA)),
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_kpm_logo),
                                    contentDescription = "KPM Fresh Mart Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "KPM Fresh Mart",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1
                                    )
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
                                                text = "12 MIN GROCERY",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.4.sp
                                                ),
                                                color = Color(0xFF1A1A1A)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Delivery Location",
                                        tint = Color(0xFFFFE066),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = selectedAddress?.let { "${it.label} · ${it.addressLine}" }
                                            ?: "Add your delivery address",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.94f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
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
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_admin_switch_btn")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)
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

                    // 3D Recessed Grocery Search Bar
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
                                    contentDescription = "Search groceries",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Search atta, dal, milk, pyaz, paneer, oil…",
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
                            text = if (isAdmin) "Grocery Store Ready to Launch" else "Fresh Harvest Updating",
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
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

        // 3. Fresh Sabzi Mandi & Kirana Hero Card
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
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_cat_produce_1797396417786),
                        contentDescription = "Fresh Sabzi Mandi and Kirana harvest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xF2053B1D),
                                        Color(0xD0065F2D),
                                        Color(0x55064E29)
                                    )
                                )
                            )
                    )
                    ShimmerGlassOverlay(
                        modifier = Modifier.matchParentSize(),
                        shimmerAlpha = 0.14f,
                        durationMs = 3600
                    )

                    Floating3DSticker(
                        drawableRes = R.drawable.stk_fresh_basket,
                        contentDescription = "Fresh grocery basket",
                        floatAmplitudeDp = 6f,
                        swayDegrees = 8f,
                        durationMs = 2500,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 8.dp)
                            .size(106.dp)
                    )

                    Floating3DSticker(
                        drawableRes = R.drawable.stk_veggie_basket,
                        contentDescription = null,
                        floatAmplitudeDp = 4f,
                        swayDegrees = 6f,
                        durationMs = 2100,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 88.dp, bottom = 8.dp)
                            .size(48.dp)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.65f)
                    ) {
                        Surface(
                            color = Color(0xFFFFD54F),
                            shadowElevation = 3.dp,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "SABZI MANDI & KIRANA · COD",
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
                            text = "Farm-Fresh Groceries in 12 Mins",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = coupons.firstOrNull()?.let { "Use ${it.code} · ${it.title}" }
                                ?: "Handpicked sabzi, dairy & daily ration at mandi rates",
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
                                    text = "Shop Sabzi & Ration",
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

        // 4. 4x2 Supermarket Grocery Department Grid
        item(key = "category_header", contentType = "section_header") {
            SectionHeaderRow(
                title = "Shop Grocery Aisles",
                badgeText = "8 DEPARTMENTS",
                actionLabel = "All Aisles",
                onAction = { onOpenCategory(ProductCategory.ALL) }
            )
        }

        item(key = "grocery_aisle_grid", contentType = "category_grid") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                aisleRows.forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCats.forEach { cat ->
                            GroceryDepartmentTile(
                                category = cat,
                                onClick = { onOpenCategory(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowCats.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 5. Active Grocery Coupon Tickets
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
                            modifier = Modifier.width(246.dp)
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

        // 6. Dedicated Budget Kirana · Under ₹99 Shelf
        if (under99Deals.isNotEmpty()) {
            item(key = "under99_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Budget Kirana · Under ₹99",
                    badgeText = "MANDI RATE",
                    actionLabel = "See More",
                    onAction = { onOpenCategory(ProductCategory.VEGETABLES) }
                )
            }
            item(key = "under99_row", contentType = "product_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(under99Deals, key = { it.id }, contentType = { "product_card" }) { prod ->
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

        // 7. Kitchen Ration & Dairy Shelf
        if (kitchenStaples.isNotEmpty()) {
            item(key = "staples_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Kitchen Ration & Dairy",
                    badgeText = "DAILY NEEDS",
                    actionLabel = "Open Aisle",
                    onAction = { onOpenCategory(ProductCategory.GROCERY) }
                )
            }
            item(key = "staples_row", contentType = "product_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(kitchenStaples, key = { it.id }, contentType = { "product_card" }) { prod ->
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

        // 8. Interactive Grocery Filter Strip + Daily Kirana & Sabzi Picks 2-Column Grid
        if (products.isNotEmpty()) {
            item(key = "picks_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Daily Kirana & Sabzi Picks",
                    badgeText = "FRESH TODAY",
                    actionLabel = "All Items",
                    onAction = { onOpenCategory(ProductCategory.ALL) }
                )
            }

            item(key = "home_filter_pills", contentType = "filter_strip") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(HomeGroceryFilter.entries, key = { it.name }) { filter ->
                        val isSelected = selectedFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilter = filter },
                            leadingIcon = when (filter) {
                                HomeGroceryFilter.ORGANIC -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Eco,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                HomeGroceryFilter.FLASH -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.LocalOffer,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                else -> null
                            },
                            label = {
                                Text(
                                    text = filter.label,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("home_filter_${filter.name}")
                        )
                    }
                }
            }

            val rows = filteredPicks.chunked(2)
            items(
                items = rows,
                key = { pair -> "pick_${selectedFilter.name}_" + pair.joinToString("_") { it.id } },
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

        // 9. Compact Secondary Doorstep Helpers (at bottom of Grocery Superstore)
        if (homeServices.isNotEmpty()) {
            item(key = "services_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Home Helpers & Repairs",
                    badgeText = "ADD-ON",
                    actionLabel = null,
                    onAction = {}
                )
            }

            item(key = "services_row", contentType = "services_strip") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(homeServices, key = { it.id }) { svc ->
                        HomeService3DCard(
                            service = svc,
                            onClick = { onServiceClick(svc) },
                            modifier = Modifier.width(196.dp)
                        )
                    }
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeText != null) {
                Surface(
                    color = extras.coralBadge.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = extras.coralBadge,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (actionLabel != null) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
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
private fun GroceryDepartmentTile(
    category: ProductCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
    val departmentLabel = when (category) {
        ProductCategory.VEGETABLES -> "Sabzi"
        ProductCategory.FRUITS -> "Fruits"
        ProductCategory.DAIRY -> "Dairy"
        ProductCategory.GROCERY -> "Atta & Dal"
        ProductCategory.FOOD_ZONE -> "Hot Food"
        ProductCategory.BAKERY -> "Bakery"
        ProductCategory.BEVERAGES -> "Drinks"
        else -> "Wellness"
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
        shape = RoundedCornerShape(16.dp),
        surfaceColor = tintBg,
        ledgeColor = ledgeTint,
        borderColor = ledgeTint,
        depthDp = 4.dp,
        tiltDegrees = 6f,
        modifier = modifier.testTag("cat_chip_${category.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .offset(y = 2.dp)
                        .width(34.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.12f))
                )
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = departmentLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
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
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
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
            Spacer(Modifier.height(8.dp))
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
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
