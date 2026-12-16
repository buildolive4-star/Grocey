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
import androidx.compose.material3.ButtonDefaults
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Crisp Blinkit-Style Top Header + Search Bar
        item(key = "top_header", contentType = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(EmeraldDeep, EmeraldPrimary)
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
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenAddressSheet)
                            .padding(vertical = 4.dp)
                            .testTag("address_selector_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Delivery Location",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "DELIVERY IN 12 MINS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = Color(0xFFFFE066)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedAddress?.let { "${it.label} · ${it.addressLine}" }
                                        ?: "Select delivery address",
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
                        Surface(
                            onClick = onOpenAdminPanel,
                            color = AdminIndigo,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("home_admin_switch_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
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

                Spacer(Modifier.height(12.dp))

                // Clean elevated search bar
                Surface(
                    onClick = onOpenSearch,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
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
                            modifier = Modifier.size(20.dp)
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

        // 2. Empty Store Bootstrap Card (only if Firestore catalog hasn't been seeded yet)
        if (products.isEmpty()) {
            item(key = "empty_catalog_banner", contentType = "empty_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.stk_fresh_basket),
                            contentDescription = null,
                            modifier = Modifier.size(84.dp)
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
                                "Your Firebase database (quick-kart-c2a67) is connected! Tap below to publish 26 groceries & 3 promo coupons live instantly."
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

        // 3. Clean Editorial Promo Hero Banner
        item(key = "hero_promo", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(152.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenCategory(ProductCategory.VEGETABLES) }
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
                                    Color(0xE0063B10),
                                    Color(0x99063B10),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                        .fillMaxWidth(0.68f)
                ) {
                    Surface(
                        color = Color(0xFFFFD54F),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "100% FARM FRESH",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1A1A1A),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Fresh Groceries in 12 Mins",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = coupons.firstOrNull()?.let { "Use ${it.code} · ${it.title}" }
                            ?: "Zero delivery fee on orders above ₹199",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. Shop by Category Strip
        item(key = "category_header", contentType = "section_header") {
            SectionHeaderRow(
                title = "Shop by Category",
                actionLabel = "See All",
                onAction = { onOpenCategory(ProductCategory.ALL) }
            )
        }

        item(key = "category_strip", contentType = "category_strip") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shopCategories, key = { it.name }) { cat ->
                    CategoryQuickChip(
                        category = cat,
                        onClick = { onOpenCategory(cat) }
                    )
                }
            }
        }

        // 5. Active Coupon Banner Strip
        if (coupons.isNotEmpty()) {
            item(key = "coupons_strip", contentType = "coupons") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(coupons, key = { it.id }) { coupon ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.saffronSoft,
                            border = BorderStroke(1.dp, extras.saffron.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = extras.saffron,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${coupon.code} · ${coupon.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = extras.onSaffronSoft
                                    )
                                    Text(
                                        text = coupon.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.onSaffronSoft.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Lightning Deals Horizontal Row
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
                            modifier = Modifier.width(164.dp)
                        )
                    }
                }
            }
        }

        // 7. Popular Bestsellers 2-Column Grid (chunked pairs inside LazyColumn for ultra-smooth scroll)
        if (popularItems.isNotEmpty()) {
            item(key = "popular_header", contentType = "section_header") {
                SectionHeaderRow(
                    title = "Daily Bestsellers",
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

        // 8. Verified Doorstep Services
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
                    HomeServiceCompactCard(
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
                    color = extras.coralBadge.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = extras.coralBadge,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
private fun CategoryQuickChip(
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(86.dp)
            .testTag("cat_chip_${category.name}")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = category.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(42.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.shortTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeServiceCompactCard(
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.testTag("service_card_${service.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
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
