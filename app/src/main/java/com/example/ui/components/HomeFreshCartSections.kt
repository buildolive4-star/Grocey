package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.ui.theme.LocalQuickKartExtras

/**
 * 6-Item Horizontal Rounded-Square 3D Category Strip matching Pages 2 & 5 "Ditto".
 */
@Composable
fun HomeQuickCategoryTiles(
    selectedCategory: ProductCategory,
    onSelectCategory: (ProductCategory) -> Unit,
    onOpenAllCategories: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item(key = "tile_veg") {
            SquareCategoryTile(
                label = "Vegetables",
                selected = selectedCategory == ProductCategory.VEGETABLES,
                onClick = { onSelectCategory(ProductCategory.VEGETABLES) }
            ) {
                Sticker3DImage(
                    resId = R.drawable.stk_veggie_basket,
                    contentDescription = "Vegetables",
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        item(key = "tile_fruit") {
            SquareCategoryTile(
                label = "Fruits",
                selected = selectedCategory == ProductCategory.FRUITS,
                onClick = { onSelectCategory(ProductCategory.FRUITS) }
            ) {
                ProductStudioArtwork(
                    artKey = ProductArtKey.APPLE,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        item(key = "tile_dairy") {
            SquareCategoryTile(
                label = "Dairy",
                selected = selectedCategory == ProductCategory.DAIRY,
                onClick = { onSelectCategory(ProductCategory.DAIRY) }
            ) {
                ProductStudioArtwork(
                    artKey = ProductArtKey.MILK,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        item(key = "tile_grocery") {
            SquareCategoryTile(
                label = "Grocery",
                selected = selectedCategory == ProductCategory.GROCERY,
                onClick = { onSelectCategory(ProductCategory.GROCERY) }
            ) {
                Sticker3DImage(
                    resId = R.drawable.stk_fresh_basket,
                    contentDescription = "Grocery",
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        item(key = "tile_snacks") {
            SquareCategoryTile(
                label = "Snacks",
                selected = selectedCategory == ProductCategory.FOOD_ZONE,
                onClick = { onSelectCategory(ProductCategory.FOOD_ZONE) }
            ) {
                ProductStudioArtwork(
                    artKey = ProductArtKey.CHAAT,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        item(key = "tile_more") {
            SquareCategoryTile(
                label = "More",
                selected = false,
                onClick = onOpenAllCategories
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF42E64C), Color(0xFF0B8A1B)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = "More categories",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SquareCategoryTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(68.dp)
            .shadow(
                elevation = if (selected) 8.dp else 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = if (selected) Color(0xFF14A827) else extras.cardShadowSpot
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFFE1FFD4), Color(0xFFC2F7B0)))
                else Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
                )
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Color(0xFF18B82B) else extras.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp)
            .testTag("home_cat_${label.lowercase()}")
    ) {
        Box(
            modifier = Modifier.size(46.dp),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            ),
            color = if (selected) Color(0xFF065A12) else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Dual Side-by-Side Promo Cards matching Page 2 "Ditto":
 * Left: Emerald Green "Fast Delivery in 30 mins" + 3D Scooter Sticker + yellow "Track Order →"
 * Right: Vivid Purple "Flat 50% OFF On Fresh Fruits" + 3D Fruit Basket Sticker + green "Shop Now →"
 */
@Composable
fun DualSplitPromoRow(
    onTrackOrderClick: () -> Unit,
    onFruitsOfferClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left: Fast Delivery Green Card
        Holographic4DCard(
            onClick = onTrackOrderClick,
            modifier = Modifier
                .weight(1f)
                .height(142.dp)
                .testTag("promo_fast_delivery"),
            shape = RoundedCornerShape(20.dp),
            elevation = 9.dp,
            borderColor = Color(0xFF56E85F),
            tiltIntensity = 0.8f
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF066312), Color(0xFF13A322), Color(0xFF2ED93D))
                        )
                    )
            ) {
                // Courier scooter 3D sticker on left
                Sticker3DImage(
                    resId = R.drawable.stk_delivery_scooter,
                    contentDescription = "Fast delivery rider",
                    floating = true,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-6).dp, y = 4.dp)
                        .size(86.dp)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.66f)
                        .padding(end = 9.dp, top = 8.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Fast\nDelivery",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 19.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.End
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = Color(0xFFFFEA38),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "in 15 mins",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp
                            ),
                            color = Color(0xFFFFEA38)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    GlossyYellowPillButton(
                        text = "Track Order",
                        onClick = onTrackOrderClick,
                        height = 29.dp,
                        horizontalPadding = 9.dp
                    )
                }
            }
        }

        // Right: Vivid Purple Flat 50% OFF Card
        Holographic4DCard(
            onClick = onFruitsOfferClick,
            modifier = Modifier
                .weight(1f)
                .height(142.dp)
                .testTag("promo_flat_50_fruits"),
            shape = RoundedCornerShape(20.dp),
            elevation = 9.dp,
            borderColor = Color(0xFFE066FF),
            tiltIntensity = 0.8f
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF530F9E), Color(0xFF9C16D4), Color(0xFFD91CE0))
                        )
                    )
            ) {
                Sticker3DImage(
                    resId = R.drawable.stk_fresh_basket,
                    contentDescription = "Fresh fruit basket",
                    floating = true,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = 6.dp)
                        .size(84.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Flat",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White.copy(alpha = 0.94f)
                        )
                        Text(
                            text = "50% OFF",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 21.sp
                            ),
                            color = Color(0xFFFFEB3B)
                        )
                        Text(
                            text = "On Fresh Fruits",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White
                        )
                    }
                    GlossyGreenPillButton(
                        text = "Shop Now",
                        showArrow = true,
                        onClick = onFruitsOfferClick,
                        height = 29.dp,
                        horizontalPadding = 10.dp,
                        fontSizeSp = 10.5f
                    )
                }
            }
        }
    }
}

/**
 * Popular Brands Strip matching Page 2 "Ditto" (Amul, Tata Salt, Fortune, Patanjali, Dabur, Maggi).
 */
@Composable
fun PopularBrandsStrip(
    onBrandClick: (String) -> Unit,
    onViewAllClick: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    data class BrandTile(val name: String, val accent: Color, val searchTerm: String, val pillBg: Color = Color.White)

    val brands = listOf(
        BrandTile("Amul", Color(0xFFE5192B), "Milk"),
        BrandTile("TATA\nSalt", Color(0xFFFFD54F), "Grocery", Color(0xFF141815)),
        BrandTile("fortune", Color(0xFFE64A19), "Oil"),
        BrandTile("Patanjali", Color(0xFF1B8A2A), "Atta"),
        BrandTile("Dabur", Color(0xFF0E7A26), "Balm"),
        BrandTile("Maggi", Color(0xFFD50000), "Chaat", Color(0xFFFFE53B))
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Sticker3DImage(
                    resId = R.drawable.stk_top_rated,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Popular Brands",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "View All →",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAllClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(brands, key = { it.name }) { brand ->
                Surface(
                    onClick = { onBrandClick(brand.searchTerm) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .width(74.dp)
                        .height(54.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (brand.pillBg != Color.White) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(brand.pillBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = brand.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.5.sp,
                                        lineHeight = 10.sp
                                    ),
                                    color = brand.accent,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = brand.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontStyle = if (brand.name == "Amul") FontStyle.Italic else FontStyle.Normal
                                ),
                                color = brand.accent,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Our Services Glossy Hero Banner + 2x2 3D Service Cards + Bottom "Everything You Need" Banner
 * matching Page 1 "Ditto"!
 */
@Composable
fun OurServicesDittoSection(
    services: List<HomeService>,
    onBookService: (HomeService) -> Unit,
    onExploreAllCategories: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Page 1 Top Glossy Green "Our Services" Hero Banner
        Holographic4DCard(
            onClick = { services.firstOrNull()?.let(onBookService) },
            shape = RoundedCornerShape(24.dp),
            elevation = 10.dp,
            borderColor = Color(0xFF70F26A),
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .testTag("services_hero_banner")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_services_hero_1797396421506),
                    contentDescription = "Our Services",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xF0044F0F),
                                    Color(0xD80A7E1B),
                                    Color(0x4514A326),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Glossy top rim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(Color.White.copy(alpha = 0.65f))
                )
                // Secure payment / verified shield sticker bottom-right matching Page 1
                Sticker3DImage(
                    resId = R.drawable.stk_secure_payment,
                    contentDescription = "Verified experts",
                    floating = true,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 8.dp, bottom = 6.dp)
                        .size(54.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)) {
                                    append("Our ")
                                }
                                withStyle(SpanStyle(color = Color(0xFFFFEA38), fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)) {
                                    append("Services")
                                }
                            },
                            fontSize = 24.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Verified 3D-rated experts right at your doorstep · Same-day slots",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            ),
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 2
                        )
                    }
                    GlossyYellowPillButton(
                        text = "Book Now",
                        onClick = { services.firstOrNull()?.let(onBookService) },
                        height = 35.dp
                    )
                }
            }
        }

        // Page 1 2x2 Glossy 3D Service Cards
        services.chunked(2).forEach { rowPair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowPair.forEach { svc ->
                    Page1ServiceCard(
                        service = svc,
                        onBook = { onBookService(svc) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowPair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Page 1 Bottom "Everything You Need, Delivered Faster!" Banner
        Holographic4DCard(
            onClick = onExploreAllCategories,
            shape = RoundedCornerShape(22.dp),
            elevation = 10.dp,
            borderColor = Color(0xFF6CF268),
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .testTag("explore_all_aisles_banner")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF044D0E), Color(0xFF0D821C), Color(0xFF29C238))
                        )
                    )
            ) {
                Sticker3DImage(
                    resId = R.drawable.stk_express_delivery,
                    contentDescription = null,
                    floating = true,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp)
                        .size(64.dp)
                )
                Sticker3DImage(
                    resId = R.drawable.stk_veggie_basket,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .size(72.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 74.dp, end = 12.dp, top = 11.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                        Text(
                            text = "Everything You Need,",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Delivered Faster!",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color(0xFFFFEA38),
                            maxLines = 1
                        )
                        Text(
                            text = "Browse all 8 aisles: Farm Veggies, Fruits, Dairy, Food & Meds.",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2
                        )
                    }
                }
                GlossyGreenPillButton(
                    text = "Explore All",
                    showArrow = true,
                    onClick = onExploreAllCategories,
                    height = 32.dp,
                    horizontalPadding = 12.dp,
                    fontSizeSp = 11f,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun Page1ServiceCard(
    service: HomeService,
    onBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stageColors = when (service.id) {
        "svc_barber" -> listOf(Color(0xFFE3F7F4), Color(0xFFC5EBE4))
        "svc_beautician" -> listOf(Color(0xFFFFECEF), Color(0xFFFFD8E2))
        "svc_mobile" -> listOf(Color(0xFFE7F2FF), Color(0xFFCDE3FF))
        else -> listOf(Color(0xFFEBF4FA), Color(0xFFD5E8F5))
    }
    val accentColor = when (service.id) {
        "svc_barber" -> Color(0xFFC62828)
        "svc_beautician" -> Color(0xFFD81B60)
        "svc_mobile" -> Color(0xFF1565C0)
        else -> Color(0xFF2E7D32)
    }
    val stickerRes = when (service.id) {
        "svc_barber" -> R.drawable.stk_schedule_calendar
        "svc_beautician" -> R.drawable.stk_reward_gift
        "svc_mobile" -> R.drawable.stk_shop_storefront
        else -> R.drawable.stk_schedule_delivery
    }

    Holographic4DCard(
        onClick = onBook,
        modifier = modifier.testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 9.dp,
        tiltIntensity = 0.8f
    ) {
        Column(modifier = Modifier.padding(9.dp)) {
            // Top 3D Service Studio Stage + Star Rating Pill (Page 1 exact!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(stageColors))
            ) {
                // Soft 3D pedestal shadow
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawOval(
                        color = accentColor.copy(alpha = 0.14f),
                        topLeft = Offset(size.width * 0.16f, size.height * 0.72f),
                        size = Size(size.width * 0.68f, size.height * 0.18f)
                    )
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = size.width * 0.55f
                        ),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                }

                // Center 3D Icon + Decorative Sticker
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Clay3DIconMedallion(
                        icon = when (service.id) {
                            "svc_barber" -> Icons.Filled.ContentCut
                            "svc_beautician" -> Icons.Filled.Spa
                            "svc_mobile" -> Icons.Filled.Smartphone
                            else -> Icons.Filled.Build
                        },
                        contentDescription = service.title,
                        tint = Color.White,
                        topColor = accentColor.copy(alpha = 0.78f),
                        bottomColor = accentColor,
                        size = 54.dp,
                        iconSize = 26.dp,
                        isSelected = true
                    )
                    Spacer(Modifier.width(4.dp))
                    Sticker3DImage(
                        resId = stickerRes,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp)
                    )
                }

                // Top-right frosted star rating pill matching Page 1
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = service.rating.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1A281D)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            // Page 1 exact bottom row: Lime "From ₹199" pill + Glossy Dark-Green "Book →" pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFCFF97A),
                    border = BorderStroke(0.8.dp, Color(0xFF96E33B))
                ) {
                    Text(
                        text = "From ₹${service.startingPrice}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        ),
                        color = Color(0xFF0A470E),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                GlossyGreenPillButton(
                    text = "Book",
                    showArrow = true,
                    onClick = onBook,
                    height = 31.dp,
                    horizontalPadding = 9.dp,
                    fontSizeSp = 11f
                )
            }
        }
    }
}
