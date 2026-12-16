package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GroceryProduct
import com.example.ui.theme.LocalQuickKartExtras

/**
 * 2-Column Glossy Popular Product Card matching Page 5 "Ditto":
 * - Top glossy green "% OFF" badge + top-right circular Heart + bottom-left "Organic" pill
 * - Title, pack subtitle, star rating, rounded green pack variant pills (500 g / 1 kg / 2 kg)
 * - Bold ₹Price + strikethrough MRP + glossy dark-green "🛒 ADD +" pill
 */
@Composable
fun ProductCard(
    product: GroceryProduct,
    selectedVariantIndex: Int,
    cartQuantity: Int,
    isWishlisted: Boolean,
    userRating: Int?,
    onSelectVariant: (Int) -> Unit,
    onAddOrIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onToggleWishlist: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val safeIndex = selectedVariantIndex.coerceIn(0, product.variants.lastIndex)
    val variant = product.variants[safeIndex]

    val heartScale by animateFloatAsState(
        targetValue = if (isWishlisted) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "heart_pop_${product.id}"
    )

    Holographic4DCard(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 9.dp,
        tiltIntensity = 0.7f,
        shimmerIntensity = 0.16f
    ) {
        Column(modifier = Modifier.padding(9.dp)) {
            // Product Artwork Stage with Page 5 floating pills
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.14f)
            ) {
                ProductStudioArtwork(
                    artKey = product.artKey,
                    modifier = Modifier.matchParentSize(),
                    isAnimated = product.isFlashDeal
                )

                // Top-left glossy green % OFF pill
                if (variant.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .shadow(5.dp, CircleShape, spotColor = Color(0xFF0A8F1B))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF39E044), Color(0xFF0A881B)))
                            )
                            .border(0.8.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                            .glossyShimmerSweep(durationMillis = 3000, shimmerAlpha = 0.28f)
                    ) {
                        Text(
                            text = "${variant.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Top-right circular Wishlist button
                Surface(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                        .testTag("wishlist_btn_${product.id}"),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.95f),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                            tint = if (isWishlisted) extras.coralBadge else Color(0xFF28422F),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Bottom-left white Organic pill (Page 5 exact style)
                if (product.isOrganic) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        shape = CircleShape,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Eco,
                                contentDescription = "Organic",
                                tint = Color(0xFF139E22),
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Organic",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color(0xFF0A6E17)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(7.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = variant.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (userRating != null) "${product.rating} · You: ${userRating}★" else "${product.rating} (${product.ratingCount})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(7.dp))

            // Variant pills (500 g / 1 kg / 2 kg) matching Page 5
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(end = 2.dp)
            ) {
                itemsIndexed(product.variants) { idx, itemVariant ->
                    val selected = idx == safeIndex
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) Color(0xFFD6F9C6)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                            .border(
                                width = if (selected) 1.3.dp else 0.8.dp,
                                color = if (selected) Color(0xFF1BB82B) else extras.cardBorder,
                                shape = CircleShape
                            )
                            .clickable { onSelectVariant(idx) }
                            .padding(horizontal = 8.dp, vertical = 3.5.dp)
                    ) {
                        Text(
                            text = itemVariant.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = if (selected) Color(0xFF065E13) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedContent(
                        targetState = variant.price,
                        transitionSpec = {
                            (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                                (slideOutVertically { it / 2 } + fadeOut())
                        },
                        label = "price_roll_${product.id}"
                    ) { priceVal ->
                        Text(
                            text = "₹$priceVal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (variant.mrp > variant.price) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "₹${variant.mrp}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                CartQuantityControl(
                    quantity = cartQuantity,
                    productId = product.id,
                    onIncrement = onAddOrIncrement,
                    onDecrement = onDecrement
                )
            }
        }
    }
}

/**
 * Wide Horizontal Glossy Category Product Card matching Page 4 "Ditto":
 * - Left: Large rounded product artwork with green % OFF pill top-left, heart top-right, ⚡ 12 min bottom-left
 * - Right: Title, star rating, rounded pack pills, bold price + MRP, glossy dark-green "🛒 ADD +" pill
 */
@Composable
fun HorizontalCategoryProductCard(
    product: GroceryProduct,
    selectedVariantIndex: Int,
    cartQuantity: Int,
    isWishlisted: Boolean,
    userRating: Int?,
    onSelectVariant: (Int) -> Unit,
    onAddOrIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onToggleWishlist: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val safeIndex = selectedVariantIndex.coerceIn(0, product.variants.lastIndex)
    val variant = product.variants[safeIndex]

    Holographic4DCard(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("cat_hcard_${product.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp,
        tiltIntensity = 0.65f,
        shimmerIntensity = 0.15f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left visual stage (Page 4 exact layout)
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(132.dp)
            ) {
                ProductStudioArtwork(
                    artKey = product.artKey,
                    modifier = Modifier.matchParentSize(),
                    isAnimated = product.isFlashDeal
                )

                if (variant.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF39E044), Color(0xFF0A881B)))
                            )
                    ) {
                        Text(
                            text = "${variant.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 9.5.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                }

                Surface(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .minimumInteractiveComponentSize()
                        .size(28.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 3.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) extras.coralBadge else Color(0xFF28422F),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Bottom-left ⚡ 12 min pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(5.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFFFA000),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = product.category.etaLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp
                            ),
                            color = Color(0xFF0D2E14)
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Right details column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (userRating != null) "${product.rating} · You: ${userRating}★" else "${product.rating} (${product.ratingCount})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    itemsIndexed(product.variants) { idx, itemVariant ->
                        val selected = idx == safeIndex
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color(0xFFD6F9C6)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.7.dp,
                                    color = if (selected) Color(0xFF1BB82B) else extras.cardBorder,
                                    shape = CircleShape
                                )
                                .clickable { onSelectVariant(idx) }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = itemVariant.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 9.5.sp
                                ),
                                color = if (selected) Color(0xFF065E13) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹${variant.price}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (variant.mrp > variant.price) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "₹${variant.mrp}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    CartQuantityControl(
                        quantity = cartQuantity,
                        productId = "cat_${product.id}",
                        onIncrement = onAddOrIncrement,
                        onDecrement = onDecrement
                    )
                }
            }
        }
    }
}

/**
 * Glossy dark-green "🛒 ADD +" pill and live stepper matching Pages 4 & 5.
 */
@Composable
fun CartQuantityControl(
    quantity: Int,
    productId: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = quantity > 0,
        transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
        label = "cart_stepper_$productId",
        modifier = modifier
    ) { inCart ->
        if (!inCart) {
            GlossyGreenPillButton(
                text = "ADD +",
                leadingIcon = Icons.Filled.ShoppingCart,
                onClick = onIncrement,
                height = 34.dp,
                horizontalPadding = 11.dp,
                fontSizeSp = 11.5f,
                testTagName = "add_btn_$productId"
            )
        } else {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .shadow(6.dp, CircleShape, spotColor = Color(0xFF0A881B))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF39E344), Color(0xFF0F9C1F), Color(0xFF045E11)))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 34.dp)
                            .clickable(onClick = onDecrement)
                            .testTag("dec_btn_$productId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Decrease quantity",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    AnimatedContent(
                        targetState = quantity,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                            } else {
                                (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                            }
                        },
                        label = "qty_digit_$productId"
                    ) { q ->
                        Text(
                            text = q.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 34.dp)
                            .clickable(onClick = onIncrement)
                            .testTag("inc_btn_$productId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Increase quantity",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Hot Deals Card matching Page 2 "Ditto":
 * - Top-right red pill "% OFF"
 * - Product artwork centered
 * - Title + price/MRP + circular glowing green "+" button (or qty badge)
 */
@Composable
fun FlashDealCard(
    product: GroceryProduct,
    cartQuantity: Int,
    onAddOrIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val variant = product.variants.first()

    Holographic4DCard(
        onClick = onClick,
        modifier = modifier
            .width(126.dp)
            .testTag("flash_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        elevation = 8.dp,
        tiltIntensity = 0.9f,
        shimmerIntensity = 0.22f
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                ProductStudioArtwork(
                    artKey = product.artKey,
                    modifier = Modifier.matchParentSize(),
                    isAnimated = true
                )
                // Bright Red "% OFF" pill top-right (Page 2 exact style!)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .shadow(4.dp, CircleShape, spotColor = Color(0xFFD91A2A))
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFFF2438), Color(0xFFFF5A36)))
                        )
                ) {
                    Text(
                        text = "${variant.discountPercent.coerceAtLeast(15)}% OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = product.name.substringBefore(" ("),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "₹${variant.mrp}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 9.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "₹${variant.price}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Circular glowing green "+" button (or active qty pill)
                if (cartQuantity == 0) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .shadow(4.dp, CircleShape, spotColor = Color(0xFF0A8F1B))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF39E344), Color(0xFF087D18)))
                            )
                            .clickable(onClick = onAddOrIncrement)
                            .testTag("hot_add_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add ${product.name}",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A881B))
                            .clickable(onClick = onAddOrIncrement)
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${cartQuantity}+",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
