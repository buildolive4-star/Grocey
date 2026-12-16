package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AddressEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.ui.components.Clay3DIconMedallion
import com.example.ui.components.FlashDealCard
import com.example.ui.components.Header4DAtmosphere
import com.example.ui.components.Holographic4DCard
import com.example.ui.components.LocalSpatial4D
import com.example.ui.components.ProductCard
import com.example.ui.components.Tactile3DCard
import com.example.ui.components.gentlePulseScale
import com.example.ui.components.glossyShimmerSweep
import com.example.ui.theme.LocalQuickKartExtras
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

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
    flashCountdownSec: Long,
    onSelectCategory: (ProductCategory) -> Unit,
    onOpenCategoryExplorer: (ProductCategory) -> Unit,
    onSelectVariant: (String, Int) -> Unit,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onBookService: (HomeService) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAddressSheet: () -> Unit,
    onOpenWishlistSheet: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val clipboard = LocalClipboardManager.current

    val searchHints = remember {
        listOf(
            "Search \"fresh red onions\"",
            "Search \"Hyderabadi chicken biryani\"",
            "Search \"Ananda dahi & milk\"",
            "Search \"online barber or mobile repair\""
        )
    }
    var hintIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2800L)
            hintIndex = (hintIndex + 1) % searchHints.size
        }
    }

    val filteredProducts = remember(products, selectedCategory) {
        if (selectedCategory == ProductCategory.ALL) products
        else products.filter { it.category == selectedCategory }
    }
    val flashProducts = remember(products) { products.filter { it.isFlashDeal } }

    fun qtyFor(product: GroceryProduct, variantIdx: Int): Int {
        val label = product.variants[variantIdx.coerceIn(0, product.variants.lastIndex)].label
        return cartItems.firstOrNull { it.product.id == product.id && it.variant.label == label }?.quantity ?: 0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        // 1. Luminous Curved 3D Emerald Delivery Header with Animated Floating Bokeh Orbs
        item(key = "header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                        spotColor = extras.headerTop.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(extras.headerTop, extras.headerMid, extras.headerBottom)
                        )
                    )
            ) {
                Header4DAtmosphere(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Location Picker
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenAddressSheet)
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("header_location_picker"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Clay3DIconMedallion(
                                icon = Icons.Filled.LocationOn,
                                contentDescription = "Delivery location",
                                tint = Color(0xFF1A1200),
                                topColor = Color(0xFFFFE066),
                                bottomColor = extras.saffron,
                                shadowColor = Color(0xFF064A19),
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFFFE57F),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "EXPRESS IN 12–18 MINS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = Color(0xFFFFE57F)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeAddress?.let { "${it.label} · ${it.houseAndStreet}" }
                                            ?: "Select your location, UP",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Change address",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // 3D Glossy Brand Pill + Wishlist Medallion
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "QuickKart",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                Brush.verticalGradient(listOf(Color(0xFFFFE066), extras.saffron))
                                            )
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "24",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            color = Color(0xFF1A1400)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = onOpenWishlistSheet,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("header_wishlist_btn"),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = "Saved wishlist",
                                        tint = if (wishlistIds.isNotEmpty()) Color(0xFFFF8A80) else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Tactile Elevated Search Bar with Smooth Animated Rotating Hints
                    Tactile3DCard(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(16.dp),
                        elevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search groceries and services",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            AnimatedContent(
                                targetState = searchHints[hintIndex],
                                transitionSpec = {
                                    (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                        (slideOutVertically { -it / 2 } + fadeOut())
                                },
                                label = "search_hint_anim",
                                modifier = Modifier.weight(1f)
                            ) { hint ->
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Text(
                                    text = "FILTER",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 3D Floating Claymorphic Quick Category Orbs
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(ProductCategory.entries) { cat ->
                            val selected = cat == selectedCategory
                            val colors = categoryClayColors(cat)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectCategory(cat) }
                                    .padding(horizontal = 3.dp, vertical = 4.dp)
                                    .testTag("quick_cat_${cat.name}")
                            ) {
                                Clay3DIconMedallion(
                                    icon = categoryIcon(cat),
                                    contentDescription = cat.title,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                                    topColor = if (selected) Color.White else colors.first,
                                    bottomColor = if (selected) Color(0xFFE2F9E8) else colors.second,
                                    shadowColor = Color(0xFF044217),
                                    size = 50.dp,
                                    iconSize = 23.dp,
                                    isSelected = selected
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = cat.shortTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) Color(0xFFFFE57F) else Color.White.copy(alpha = 0.94f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Luminous Floating Store Status & WhatsApp Quick Order Pill
        item(key = "status_strip") {
            Spacer(Modifier.height(12.dp))
            Tactile3DCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .gentlePulseScale(0.85f, 1.25f)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "OPEN NOW · Aahana Organic",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        onClick = {
                            clipboard.setText(AnnotatedString("+91 9762694570"))
                            onShowMessage("WhatsApp Order number copied: +91 9762694570")
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy WhatsApp Order number",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "WA: 9762694570",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 3. 3D Perspective Coverflow Studio Photography Hero Carousel
        item(key = "hero_carousel") {
            Spacer(Modifier.height(14.dp))
            HeroPromoCarousel3D(
                onApplyFirst50 = { onApplyCoupon("FIRST50") },
                onExploreFood = { onOpenCategoryExplorer(ProductCategory.FOOD_ZONE) },
                onBookBarber = { services.firstOrNull()?.let(onBookService) }
            )
        }

        // 4. Lightning Deals with Pulsing Countdown Timer
        item(key = "flash_deals") {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = extras.saffron,
                        modifier = Modifier
                            .size(24.dp)
                            .gentlePulseScale(0.92f, 1.15f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Lightning Deals",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(11.dp), spotColor = extras.saffron.copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(11.dp))
                        .background(extras.saffronSoft)
                        .glossyShimmerSweep(durationMillis = 2600, shimmerAlpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = extras.onSaffronSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatCountdown(flashCountdownSec),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = extras.onSaffronSoft
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(flashProducts, key = { "flash_${it.id}" }) { product ->
                    val defaultVariant = product.variants.first()
                    val qty = cartItems.firstOrNull {
                        it.product.id == product.id && it.variant.label == defaultVariant.label
                    }?.quantity ?: 0
                    FlashDealCard(
                        product = product,
                        cartQuantity = qty,
                        onAddOrIncrement = { onUpdateCart(product.id, defaultVariant.label, 1) },
                        onDecrement = { onUpdateCart(product.id, defaultVariant.label, -1) },
                        onClick = { onProductClick(product) }
                    )
                }
            }
        }

        // 5. Popular Products Header + 2-Column Tactile 3D Product Grid
        item(key = "popular_header") {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (selectedCategory == ProductCategory.ALL) "Popular Products" else selectedCategory.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Fresh · Quality Checked · Tap Pack Size",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${filteredProducts.size} items",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        val chunkedProducts = filteredProducts.chunked(2)
        items(chunkedProducts.size, key = { "row_${selectedCategory.name}_$it" }) { rowIndex ->
            val pair = chunkedProducts[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { product ->
                    val vIdx = selectedVariants[product.id] ?: 0
                    val variant = product.variants[vIdx.coerceIn(0, product.variants.lastIndex)]
                    ProductCard(
                        product = product,
                        selectedVariantIndex = vIdx,
                        cartQuantity = qtyFor(product, vIdx),
                        isWishlisted = wishlistIds.contains(product.id),
                        userRating = userRatings[product.id],
                        onSelectVariant = { onSelectVariant(product.id, it) },
                        onAddOrIncrement = { onUpdateCart(product.id, variant.label, 1) },
                        onDecrement = { onUpdateCart(product.id, variant.label, -1) },
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onCardClick = { onProductClick(product) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // 6. Special Food Partner & Bakery 3D Tactile Showcase Banner
        item(key = "food_partner_showcase") {
            Spacer(Modifier.height(22.dp))
            Tactile3DCard(
                onClick = { onOpenCategoryExplorer(ProductCategory.FOOD_ZONE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = 10.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_food_1797396419481),
                        contentDescription = "Special Food Partner Chicken Biryani, Pizza Zone and Street Food",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xEE1C0C05),
                                        Color(0xBA471A06),
                                        Color(0x18000000)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(extras.saffron)
                                .glossyShimmerSweep(durationMillis = 2800, shimmerAlpha = 0.35f)
                        ) {
                            Text(
                                text = "SPECIAL FOOD PARTNER",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF1F1400),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Biryani, Pizza Zone &\nStreet Food",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Freshly prepared · Hot delivery in 22 mins",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { onOpenCategoryExplorer(ProductCategory.FOOD_ZONE) },
                                color = Color.White,
                                shape = RoundedCornerShape(11.dp),
                                shadowElevation = 4.dp
                            ) {
                                Text(
                                    text = "Order Hot Food →",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extras.spiceAccentDark,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                            Surface(
                                onClick = { onOpenCategoryExplorer(ProductCategory.BAKERY) },
                                color = Color.White.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(11.dp)
                            ) {
                                Text(
                                    text = "Cakes",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Doorstep Home Services ("Our Services") with 3D Clay Tiles
        item(key = "doorstep_services") {
            Spacer(Modifier.height(24.dp))
            Tactile3DCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(26.dp),
                elevation = 10.dp
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_services_hero_1797396421506),
                            contentDescription = "QuickKart Doorstep Home Services",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xEB045218), Color(0x99097A28), Color(0x11000000))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Our Services",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Verified 3D-rated experts right at\nyour doorstep · Same-day slots",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        services.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { svc ->
                                    ServiceTileCard3D(
                                        service = svc,
                                        onClick = { onBookService(svc) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Shop by Category 3D Showcase + Luminous Promise Badges
        item(key = "fresh_produce_showcase") {
            Spacer(Modifier.height(24.dp))
            Tactile3DCard(
                onClick = { onOpenCategoryExplorer(ProductCategory.VEGETABLES) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cat_produce_1797396417786),
                        contentDescription = "Farm fresh produce selection",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .shadow(6.dp, RoundedCornerShape(18.dp), spotColor = extras.cardShadowSpot)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Everything You Need, Delivered Faster!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Browse all 8 aisles: Farm Veggies, Fruits, Dairy, Grocery, Food, Cakes & Meds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Explore All Categories",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            PromiseBadgesRow()
        }
    }
}

@Composable
private fun HeroPromoCarousel3D(
    onApplyFirst50: () -> Unit,
    onExploreFood: () -> Unit,
    onBookBarber: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val pagerState = rememberPagerState(pageCount = { 3 })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4200L)
            val next = (pagerState.currentPage + 1) % 3
            pagerState.animateScrollToPage(next)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
            val scale = 1f - (absOffset * 0.08f)
            val rotY = (pageOffset.coerceIn(-1f, 1f)) * -14f
            val alpha = 1f - (absOffset * 0.22f)

            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationY = rotY
                    this.alpha = alpha
                    cameraDistance = 14f * density
                }
            ) {
                when (page) {
                    0 -> PromoSlideCard3D(
                        imageRes = R.drawable.img_hero_groceries_1797396418435,
                        badgeText = "GRAND OPENING OFFER",
                        title = "Flat ₹50 OFF",
                        subtitle = "On grocery orders of ₹499+ · Code: FIRST50",
                        ctaText = "Apply FIRST50",
                        scrimStart = Color(0xF0044F18),
                        scrimMid = Color(0xB80A872E),
                        onCtaClick = onApplyFirst50
                    )
                    1 -> PromoSlideCard3D(
                        imageRes = R.drawable.img_banner_food_1797396419481,
                        badgeText = "HOT KITCHEN EXPRESS",
                        title = "Biryani & Pizza Zone",
                        subtitle = "Freshly cooked hot meals delivered in 22 mins",
                        ctaText = "Explore Menu",
                        scrimStart = Color(0xF02B1105),
                        scrimMid = Color(0xB885300F),
                        onCtaClick = onExploreFood
                    )
                    else -> PromoSlideCard3D(
                        imageRes = R.drawable.img_services_hero_1797396421506,
                        badgeText = "DOORSTEP PROS",
                        title = "Salon & Repairs",
                        subtitle = "Online Barber, Beautician & Mobile Fix from ₹199",
                        ctaText = "Book Slot",
                        scrimStart = Color(0xF0044222),
                        scrimMid = Color(0xB80A7340),
                        onCtaClick = onBookBarber
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(if (active) 24.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else extras.cardBorder
                        )
                )
            }
        }
    }
}

@Composable
private fun PromoSlideCard3D(
    imageRes: Int,
    badgeText: String,
    title: String,
    subtitle: String,
    ctaText: String,
    scrimStart: Color,
    scrimMid: Color,
    onCtaClick: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val spatial = LocalSpatial4D.current

    Holographic4DCard(
        onClick = onCtaClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(186.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = 12.dp,
        tiltIntensity = 1.15f,
        shimmerIntensity = 0.28f
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Far 4D Parallax Backdrop Layer (overscaled + shifts opposite to device tilt)
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.14f
                        scaleY = 1.14f
                        translationX = -spatial.tiltX * 16.dp.toPx()
                        translationY = -spatial.tiltY * 12.dp.toPx()
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(scrimStart, scrimMid, Color(0x16000000))
                        )
                    )
            )
            // Near 4D Foreground Layer (floats forward with device tilt)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = spatial.tiltX * 8.dp.toPx()
                        translationY = spatial.tiltY * 6.dp.toPx()
                    }
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(extras.saffron)
                        .glossyShimmerSweep(durationMillis = 2500, shimmerAlpha = 0.38f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalOffer,
                            contentDescription = null,
                            tint = Color(0xFF1F1400),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1F1400)
                        )
                    }
                }
                Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.93f),
                        maxLines = 2
                    )
                }
                Button(
                    onClick = onCtaClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF045218)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceTileCard3D(
    service: HomeService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val (clayTop, clayBottom) = when (service.id) {
        "svc_barber" -> Color(0xFF34D369) to Color(0xFF058C30)
        "svc_beautician" -> Color(0xFFFF7EB3) to Color(0xFFE03177)
        "svc_mobile" -> Color(0xFF56B4FF) to Color(0xFF1A73E8)
        else -> Color(0xFFFFBE3B) to Color(0xFFE07B00)
    }

    Holographic4DCard(
        onClick = onClick,
        modifier = modifier.testTag("service_tile_${service.id}"),
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        elevation = 7.dp,
        tiltIntensity = 0.9f,
        shimmerIntensity = 0.22f
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Clay3DIconMedallion(
                    icon = serviceIcon(service.id),
                    contentDescription = service.title,
                    tint = Color.White,
                    topColor = clayTop,
                    bottomColor = clayBottom,
                    size = 44.dp,
                    iconSize = 21.dp
                )
                Surface(
                    color = extras.saffronSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = extras.starAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${service.rating}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = extras.onSaffronSoft
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = service.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "From ₹${service.startingPrice}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Book →",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun PromiseBadgesRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        PromisePill(Icons.Filled.Bolt, "12-Min\nExpress", Color(0xFFFFBE3B), Color(0xFFE07B00), Modifier.weight(1f))
        PromisePill(Icons.Filled.Verified, "Quality\nChecked", Color(0xFF34D369), Color(0xFF058C30), Modifier.weight(1f))
        PromisePill(Icons.Filled.CheckCircle, "Instant\nRefund", Color(0xFF56B4FF), Color(0xFF1A73E8), Modifier.weight(1f))
        PromisePill(Icons.Filled.SupportAgent, "24×7\nSupport", Color(0xFFFF7EB3), Color(0xFFE03177), Modifier.weight(1f))
    }
}

@Composable
private fun PromisePill(
    icon: ImageVector,
    label: String,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier
) {
    Tactile3DCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Clay3DIconMedallion(
                icon = icon,
                contentDescription = null,
                tint = Color.White,
                topColor = topColor,
                bottomColor = bottomColor,
                size = 34.dp,
                iconSize = 17.dp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 13.sp
            )
        }
    }
}

private fun categoryClayColors(cat: ProductCategory): Pair<Color, Color> = when (cat) {
    ProductCategory.ALL -> Color(0xFF34D369) to Color(0xFF0B8A30)
    ProductCategory.VEGETABLES -> Color(0xFF4ADE80) to Color(0xFF15803D)
    ProductCategory.FRUITS -> Color(0xFFFF7675) to Color(0xFFD63031)
    ProductCategory.DAIRY -> Color(0xFF60A5FA) to Color(0xFF2563EB)
    ProductCategory.GROCERY -> Color(0xFFFBBF24) to Color(0xFFD97706)
    ProductCategory.FOOD_ZONE -> Color(0xFFFB923C) to Color(0xFFEA580C)
    ProductCategory.BAKERY -> Color(0xFFF472B6) to Color(0xFFDB2777)
    ProductCategory.BEVERAGES -> Color(0xFF2DD4BF) to Color(0xFF0D9488)
    ProductCategory.MEDICINES -> Color(0xFFA78BFA) to Color(0xFF7C3AED)
}

fun categoryIcon(cat: ProductCategory): ImageVector = when (cat) {
    ProductCategory.ALL -> Icons.Filled.ShoppingBag
    ProductCategory.VEGETABLES -> Icons.Filled.Eco
    ProductCategory.FRUITS -> Icons.Filled.LocalOffer
    ProductCategory.DAIRY -> Icons.Filled.WaterDrop
    ProductCategory.GROCERY -> Icons.Filled.LocalGroceryStore
    ProductCategory.FOOD_ZONE -> Icons.Filled.LocalPizza
    ProductCategory.BAKERY -> Icons.Filled.Cake
    ProductCategory.BEVERAGES -> Icons.Filled.LocalCafe
    ProductCategory.MEDICINES -> Icons.Filled.MedicalServices
}

fun serviceIcon(serviceId: String): ImageVector = when (serviceId) {
    "svc_barber" -> Icons.Filled.ContentCut
    "svc_beautician" -> Icons.Filled.FaceRetouchingNatural
    "svc_mobile" -> Icons.Filled.PhoneAndroid
    else -> Icons.Filled.Build
}

private fun formatCountdown(totalSec: Long): String {
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}
