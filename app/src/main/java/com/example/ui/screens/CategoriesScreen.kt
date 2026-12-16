package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.ProductCategory
import com.example.ui.components.FreshCartEmeraldBackdrop
import com.example.ui.components.FreshCartTopBarRow
import com.example.ui.components.HorizontalCategoryProductCard
import com.example.ui.components.ProductArtKey
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.Sticker3DImage
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun CategoriesScreen(
    products: List<GroceryProduct>,
    selectedCategory: ProductCategory,
    selectedVariants: Map<String, Int>,
    cartItems: List<CartItemDetail>,
    wishlistIds: Set<String>,
    userRatings: Map<String, Int>,
    userInitials: String,
    onSelectCategory: (ProductCategory) -> Unit,
    onSelectVariant: (String, Int) -> Unit,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAccountTab: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val railCategories = remember {
        ProductCategory.entries.filter { it != ProductCategory.ALL }
    }
    var activeFilter by remember { mutableStateOf("All") }

    val filteredProducts = remember(products, selectedCategory, activeFilter) {
        val base = products.filter { it.category == selectedCategory }
        when (activeFilter) {
            "Best Sellers" -> base.filter { it.isPopular || it.rating >= 4.7f }
            "Organic" -> base.filter { it.isOrganic }
            "Under ₹50" -> base.filter { it.variants.first().price <= 50 }
            else -> base
        }.ifEmpty { base }
    }

    val bannerStickerRes = when (selectedCategory) {
        ProductCategory.VEGETABLES -> R.drawable.stk_veggie_basket
        ProductCategory.FRUITS -> R.drawable.stk_fresh_basket
        ProductCategory.DAIRY -> R.drawable.stk_fresh_basket
        ProductCategory.GROCERY -> R.drawable.stk_shop_storefront
        ProductCategory.FOOD_ZONE -> R.drawable.stk_15min_courier
        ProductCategory.BAKERY -> R.drawable.stk_reward_gift
        ProductCategory.BEVERAGES -> R.drawable.stk_special_offer
        else -> R.drawable.stk_secure_payment
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Page 4 Exact Glossy FreshCart Header + Glossy Category Hero Bar
        FreshCartEmeraldBackdrop(bottomCornerRadius = 26.dp) {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                FreshCartTopBarRow(
                    userInitials = userInitials,
                    showSearchOrbInsteadOfBell = true,
                    onActionOrbClick = onOpenSearch,
                    onAvatarClick = onOpenAccountTab
                )

                // Glossy green active category banner (Page 4 exact!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(74.dp)
                        .shadow(10.dp, RoundedCornerShape(22.dp), spotColor = Color(0xFF034A0C))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0A8A1C), Color(0xFF28C936), Color(0xFF5CE349))
                            )
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = categoryIcon(selectedCategory),
                                contentDescription = null,
                                tint = Color(0xFFD6FF78),
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = selectedCategory.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${filteredProducts.size} fresh items · Delivery in ${selectedCategory.etaLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.94f),
                                    maxLines = 1
                                )
                            }
                        }
                        Sticker3DImage(
                            resId = bannerStickerRes,
                            contentDescription = null,
                            floating = true,
                            modifier = Modifier.size(66.dp)
                        )
                    }
                }
            }
        }

        // Split Pane: Left Glossy 3D Category Rail + Right Filter Chips & Wide Horizontal Product Cards (Page 4 exact!)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp)
        ) {
            // Left Vertical 3D Category Tile Rail
            LazyColumn(
                modifier = Modifier
                    .width(82.dp)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(railCategories, key = { it.name }) { cat ->
                    val selected = cat == selectedCategory
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        label = "rail_txt_${cat.name}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (selected) 9.dp else 4.dp,
                                shape = RoundedCornerShape(18.dp),
                                spotColor = if (selected) Color(0xFF0FA820) else extras.cardShadowSpot
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF42E64C), Color(0xFF0EA320), Color(0xFF046111))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
                                    )
                                }
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) Color(0xFFA8FF80) else extras.cardBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                onSelectCategory(cat)
                                activeFilter = "All"
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("cat_rail_${cat.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                selected -> Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = cat.shortTitle,
                                    tint = Color(0xFFE5FF94),
                                    modifier = Modifier.size(26.dp)
                                )
                                cat == ProductCategory.FRUITS -> ProductStudioArtwork(ProductArtKey.APPLE, Modifier.size(34.dp))
                                cat == ProductCategory.DAIRY -> ProductStudioArtwork(ProductArtKey.MILK, Modifier.size(34.dp))
                                cat == ProductCategory.BAKERY -> ProductStudioArtwork(ProductArtKey.CAKE, Modifier.size(34.dp))
                                else -> Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = cat.shortTitle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = cat.shortTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp
                            ),
                            color = textColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right Pane: Filter Pills + Wide Horizontal Product Cards
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Horizontal Filter Chips (Page 4 exact: All glowing green, Best Sellers, Organic, Under ₹50)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(listOf("All", "Best Sellers", "Organic", "Under ₹50")) { tag ->
                        val active = activeFilter == tag
                        Box(
                            modifier = Modifier
                                .shadow(
                                    elevation = if (active) 6.dp else 2.dp,
                                    shape = CircleShape,
                                    spotColor = if (active) Color(0xFF0DA81F) else extras.cardShadowSpot
                                )
                                .clip(CircleShape)
                                .background(
                                    if (active) Brush.verticalGradient(listOf(Color(0xFF3CE345), Color(0xFF0A851A)))
                                    else Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color(0xFFA0FF82) else extras.cardBorder,
                                    shape = CircleShape
                                )
                                .clickable { activeFilter = tag }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (tag == "Organic") {
                                    Icon(
                                        imageVector = Icons.Filled.Eco,
                                        contentDescription = null,
                                        tint = if (active) Color.White else Color(0xFF139E22),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                }
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 8.dp, end = 12.dp, top = 2.dp, bottom = 124.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    items(filteredProducts, key = { "cat_item_${it.id}" }) { prod ->
                        val vIdx = selectedVariants[prod.id] ?: 0
                        val activeVariant = prod.variants[vIdx.coerceIn(0, prod.variants.lastIndex)]
                        val qty = cartItems.firstOrNull {
                            it.product.id == prod.id && it.variant.label == activeVariant.label
                        }?.quantity ?: 0

                        HorizontalCategoryProductCard(
                            product = prod,
                            selectedVariantIndex = vIdx,
                            cartQuantity = qty,
                            isWishlisted = wishlistIds.contains(prod.id),
                            userRating = userRatings[prod.id],
                            onSelectVariant = { onSelectVariant(prod.id, it) },
                            onAddOrIncrement = { onUpdateCart(prod.id, activeVariant.label, 1) },
                            onDecrement = { onUpdateCart(prod.id, activeVariant.label, -1) },
                            onToggleWishlist = { onToggleWishlist(prod.id) },
                            onCardClick = { onProductClick(prod) }
                        )
                    }
                }
            }
        }
    }
}
