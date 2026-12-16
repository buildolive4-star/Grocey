package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AddressEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.ui.components.DualSplitPromoRow
import com.example.ui.components.FlashDealCard
import com.example.ui.components.FreshCartEmeraldBackdrop
import com.example.ui.components.FreshCartTopBarRow
import com.example.ui.components.GlossyGreenPillButton
import com.example.ui.components.GlossyYellowPillButton
import com.example.ui.components.Holographic4DCard
import com.example.ui.components.HomeQuickCategoryTiles
import com.example.ui.components.OurServicesDittoSection
import com.example.ui.components.PopularBrandsStrip
import com.example.ui.components.ProductCard
import com.example.ui.components.Sticker3DImage
import com.example.ui.theme.LocalQuickKartExtras
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    products: List<GroceryProduct>,
    services: List<HomeService>,
    selectedCategory: ProductCategory,
    selectedVariants: Map<String, Int>,
    cartItems: List<CartItemDetail>,
    wishlistIds: Set<String>,
    userRatings: Map<String, Int>,
    activeAddress: AddressEntity?,
    userInitials: String,
    flashCountdownSec: Long,
    onSelectCategory: (ProductCategory) -> Unit,
    onOpenCategoryExplorer: (ProductCategory) -> Unit,
    onSelectVariant: (String, Int) -> Unit,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onBookService: (HomeService) -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenAddressSheet: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOrdersTab: () -> Unit,
    onOpenAccountTab: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val hotDeals = remember(products) { products.filter { it.isFlashDeal } }
    val filteredPopular = remember(products, selectedCategory) {
        if (selectedCategory == ProductCategory.ALL) products
        else products.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Page 2 Exact FreshCart Glossy Green Header + Location + QuickCart + Search Bar + Hero Carousel
        item(key = "freshcart_hero_header") {
            Box {
                FreshCartEmeraldBackdrop(bottomCornerRadius = 30.dp) {
                    Column(modifier = Modifier.padding(bottom = 14.dp)) {
                        FreshCartTopBarRow(
                            userInitials = userInitials,
                            notificationCount = 3,
                            onActionOrbClick = onOpenNotifications,
                            onAvatarClick = onOpenAccountTab
                        )

                        // Location Dropdown Pill + Glowing QuickCart ⚡ Pill (Page 2 exact!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = onOpenAddressSheet,
                                shape = CircleShape,
                                color = Color(0xFF044F10).copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color(0xFF7CF77E).copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("location_selector_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Location",
                                        tint = Color(0xFFFFEA38),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = activeAddress?.let { "${it.label} - ${it.houseAndStreet}" }
                                            ?: "Home - Flat 402, Gomti Nagar",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(8.dp))

                            // Glowing QuickCart ⚡ Express Pill (Page 2 exact!)
                            Box(
                                modifier = Modifier
                                    .shadow(8.dp, CircleShape, spotColor = Color(0xFF8CFF52))
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF044C0E), Color(0xFF0B8A1E)))
                                    )
                                    .border(1.3.dp, Color(0xFF9BFF68), CircleShape)
                                    .clickable {
                                        onApplyCoupon("FREEDEL")
                                        onShowMessage("QuickCart Express active · 12–15 min delivery!")
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("quickcart_express_pill")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "QuickCart",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFFFEA38),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Rounded White Search Bar with Glossy Green "Filter" Pill (Pages 2 & 5 exact!)
                        Surface(
                            onClick = { onOpenSearch("") },
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 8.dp,
                            border = BorderStroke(1.2.dp, Color(0xFFD7F8DB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(48.dp)
                                .testTag("home_search_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 14.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = Color(0xFF0B6B18),
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Search \"Fresh Fruits, Vegetables...\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF6B7F70),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                GlossyGreenPillButton(
                                    text = "Filter",
                                    leadingIcon = Icons.Filled.Tune,
                                    onClick = { onOpenSearch("") },
                                    height = 36.dp,
                                    horizontalPadding = 12.dp,
                                    fontSizeSp = 12f
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // 4D Hero Banner Carousel (Pages 2 & 5 slides!)
                        FreshCartHeroCarousel(
                            onShopOrganic = { onOpenCategoryExplorer(ProductCategory.VEGETABLES) },
                            onShopFood = { onOpenCategoryExplorer(ProductCategory.FOOD_ZONE) },
                            onApplyFirst50 = { onApplyCoupon("FIRST50") }
                        )
                    }
                }
            }
        }

        // 2. 6-Item Horizontal Rounded-Square 3D Category Cards (Pages 2 & 5 exact!)
        item(key = "quick_category_tiles") {
            HomeQuickCategoryTiles(
                selectedCategory = selectedCategory,
                onSelectCategory = { cat ->
                    if (selectedCategory == cat) onSelectCategory(ProductCategory.ALL)
                    else onSelectCategory(cat)
                },
                onOpenAllCategories = { onOpenCategoryExplorer(ProductCategory.VEGETABLES) }
            )
        }

        // 3. Dual Side-by-Side Promo Cards: Fast Delivery (Green) + Flat 50% OFF (Purple) (Page 2 exact!)
        item(key = "dual_split_promos") {
            DualSplitPromoRow(
                onTrackOrderClick = onOpenOrdersTab,
                onFruitsOfferClick = { onOpenCategoryExplorer(ProductCategory.FRUITS) }
            )
        }

        // 4. Hot Deals Horizontal Rail (Page 2 exact!)
        item(key = "hot_deals_section") {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFF4D1C),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Hot Deals",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.width(8.dp))
                        val mins = (flashCountdownSec % 3600) / 60
                        val secs = flashCountdownSec % 60
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFEFE6),
                            border = BorderStroke(0.8.dp, Color(0xFFFFB085))
                        ) {
                            Text(
                                text = String.format("Ends %02d:%02d", mins, secs),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                ),
                                color = Color(0xFFD84315),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "View All →",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenSearch("") }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(9.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(hotDeals, key = { "hot_${it.id}" }) { product ->
                        val firstVar = product.variants.first()
                        val qty = cartItems.firstOrNull {
                            it.product.id == product.id && it.variant.label == firstVar.label
                        }?.quantity ?: 0
                        FlashDealCard(
                            product = product,
                            cartQuantity = qty,
                            onAddOrIncrement = { onUpdateCart(product.id, firstVar.label, 1) },
                            onDecrement = { onUpdateCart(product.id, firstVar.label, -1) },
                            onClick = { onProductClick(product) }
                        )
                    }
                }
            }
        }

        // 5. Popular Brands Strip (Page 2 exact!)
        item(key = "popular_brands") {
            PopularBrandsStrip(
                onBrandClick = { term -> onOpenSearch(term) },
                onViewAllClick = { onOpenSearch("") }
            )
        }

        // 6. Popular Products Header + 2-Column Glossy Cards (Page 5 exact!)
        item(key = "popular_products_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        tint = Color(0xFF14A827),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (selectedCategory == ProductCategory.ALL) "Popular Products"
                        else selectedCategory.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    onClick = { onOpenCategoryExplorer(selectedCategory) },
                    shape = CircleShape,
                    color = Color(0xFFDDF9C9),
                    border = BorderStroke(1.dp, Color(0xFF8BE269))
                ) {
                    Text(
                        text = "${filteredPopular.size} items →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF0A6616),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }
        }

        val rows = filteredPopular.take(8).chunked(2)
        items(rows, key = { pair -> "pop_row_${pair.joinToString("_") { it.id }}" }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { prod ->
                    val vIdx = selectedVariants[prod.id] ?: 0
                    val activeVariant = prod.variants[vIdx.coerceIn(0, prod.variants.lastIndex)]
                    val qty = cartItems.firstOrNull {
                        it.product.id == prod.id && it.variant.label == activeVariant.label
                    }?.quantity ?: 0
                    ProductCard(
                        product = prod,
                        selectedVariantIndex = vIdx,
                        cartQuantity = qty,
                        isWishlisted = wishlistIds.contains(prod.id),
                        userRating = userRatings[prod.id],
                        onSelectVariant = { onSelectVariant(prod.id, it) },
                        onAddOrIncrement = { onUpdateCart(prod.id, activeVariant.label, 1) },
                        onDecrement = { onUpdateCart(prod.id, activeVariant.label, -1) },
                        onToggleWishlist = { onToggleWishlist(prod.id) },
                        onCardClick = { onProductClick(prod) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // 7. Page 1 Exact "Our Services" Banner + 2x2 Glossy Service Cards + "Everything You Need" Footer Banner!
        item(key = "our_services_ditto") {
            OurServicesDittoSection(
                services = services,
                onBookService = onBookService,
                onExploreAllCategories = { onOpenCategoryExplorer(ProductCategory.VEGETABLES) }
            )
        }
    }
}

@Composable
private fun FreshCartHeroCarousel(
    onShopOrganic: () -> Unit,
    onShopFood: () -> Unit,
    onApplyFirst50: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % 4
            pagerState.animateScrollToPage(next)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 14.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            when (page) {
                // Slide 0: Page 2 Exact "100% Organic Fresh & Healthy Groceries"
                0 -> HeroBannerSlide(
                    badgeText = "100% Organic",
                    headlineWhite = "Fresh & Healthy",
                    headlineYellow = "Groceries",
                    subtitle = "Delivered To Your Home",
                    ctaText = "Shop Now",
                    bgImageRes = R.drawable.img_hero_groceries_1797396418435,
                    stickerRes = R.drawable.stk_fresh_basket,
                    scrimColors = listOf(Color(0xEA034E0D), Color(0xBB0B7E19), Color(0x280B7E19)),
                    onClick = onShopOrganic
                )

                // Slide 1: Page 5 Exact "Fresh & Healthy Vegetables · Straight from Farm"
                1 -> HeroBannerSlide(
                    badgeText = "Farm Direct",
                    headlineWhite = "Fresh & Healthy",
                    headlineYellow = "Vegetables",
                    subtitle = "Straight from Farm to Your Home",
                    ctaText = "Shop Now",
                    bgImageRes = R.drawable.img_cat_produce_1797396417786,
                    stickerRes = R.drawable.stk_veggie_basket,
                    scrimColors = listOf(Color(0xEA4A2504), Color(0xCC6B3A09), Color(0x331B5E20)),
                    onClick = onShopOrganic
                )

                // Slide 2: Special Food Partner Biryani & Pizza
                2 -> HeroBannerSlide(
                    badgeText = "Hot Kitchen · 20 Min",
                    headlineWhite = "Special Food",
                    headlineYellow = "Biryani & Pizza",
                    subtitle = "Piping hot meals at your doorstep",
                    ctaText = "Order Hot",
                    bgImageRes = R.drawable.img_banner_food_1797396419481,
                    stickerRes = R.drawable.stk_15min_courier,
                    scrimColors = listOf(Color(0xEE591202), Color(0xC2992708), Color(0x33B33A00)),
                    onClick = onShopFood
                )

                // Slide 3: Grand Opening FIRST50 Offer
                else -> HeroBannerSlide(
                    badgeText = "Grand Opening",
                    headlineWhite = "Flat ₹50 OFF",
                    headlineYellow = "CODE: FIRST50",
                    subtitle = "Apply instantly on orders above ₹499",
                    ctaText = "Apply Now",
                    bgImageRes = R.drawable.img_hero_groceries_1797396418435,
                    stickerRes = R.drawable.stk_special_offer,
                    scrimColors = listOf(Color(0xEE083B5E), Color(0xC40D6E48), Color(0x3318A83B)),
                    onClick = onApplyFirst50
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Page indicator dots matching Pages 2 & 5 (green pill active dot + white dots)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { idx ->
                val active = pagerState.currentPage == idx
                val color by animateColorAsState(
                    targetValue = if (active) Color(0xFF9EFF4D) else Color.White.copy(alpha = 0.65f),
                    label = "hero_dot_$idx"
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun HeroBannerSlide(
    badgeText: String,
    headlineWhite: String,
    headlineYellow: String,
    subtitle: String,
    ctaText: String,
    bgImageRes: Int,
    stickerRes: Int,
    scrimColors: List<Color>,
    onClick: () -> Unit
) {
    Holographic4DCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        elevation = 10.dp,
        borderColor = Color(0xFF8CFF78),
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = bgImageRes),
                contentDescription = headlineYellow,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(scrimColors))
            )
            Sticker3DImage(
                resId = stickerRes,
                contentDescription = null,
                floating = true,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 4.dp)
                    .size(106.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF064C0F).copy(alpha = 0.85f),
                    border = BorderStroke(0.9.dp, Color(0xFF88FF66))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = Color(0xFF88FF66),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                Column {
                    Text(
                        text = headlineWhite,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = headlineYellow,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 25.sp
                        ),
                        color = Color(0xFFFFEA38),
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }

                GlossyYellowPillButton(
                    text = ctaText,
                    onClick = onClick,
                    height = 33.dp,
                    horizontalPadding = 14.dp
                )
            }
        }
    }
}

fun categoryIcon(cat: ProductCategory): ImageVector = when (cat) {
    ProductCategory.ALL -> Icons.Filled.GridView
    ProductCategory.VEGETABLES -> Icons.Filled.Eco
    ProductCategory.FRUITS -> Icons.Filled.LocalFlorist
    ProductCategory.DAIRY -> Icons.Filled.LocalGroceryStore
    ProductCategory.GROCERY -> Icons.Filled.ShoppingBag
    ProductCategory.FOOD_ZONE -> Icons.Filled.Fastfood
    ProductCategory.BAKERY -> Icons.Filled.Cake
    ProductCategory.BEVERAGES -> Icons.Filled.LocalCafe
    ProductCategory.MEDICINES -> Icons.Filled.LocalPharmacy
}

fun serviceIcon(serviceId: String): ImageVector = when (serviceId) {
    "svc_barber" -> Icons.Filled.ContentCut
    "svc_beautician" -> Icons.Filled.Spa
    "svc_mobile" -> Icons.Filled.Smartphone
    else -> Icons.Filled.Build
}
