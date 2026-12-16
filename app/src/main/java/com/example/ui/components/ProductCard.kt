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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
        targetValue = if (isWishlisted) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "heart_pop_${product.id}"
    )

    Holographic4DCard(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(20.dp),
        elevation = 8.dp,
        tiltIntensity = 0.75f,
        shimmerIntensity = 0.18f
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // 3D Studio Artwork + Floating Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.12f)
            ) {
                ProductStudioArtwork(
                    artKey = product.artKey,
                    modifier = Modifier.matchParentSize(),
                    isAnimated = product.isFlashDeal
                )

                // Top-left glossy discount & organic badges
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (variant.discountPercent > 0) {
                        Box(
                            modifier = Modifier
                                .shadow(4.dp, RoundedCornerShape(8.dp), spotColor = MaterialTheme.colorScheme.primary)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(extras.headerTop, extras.headerBottom)
                                    )
                                )
                                .glossyShimmerSweep(durationMillis = 3200, shimmerAlpha = 0.25f)
                        ) {
                            Text(
                                text = "${variant.discountPercent}% OFF",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                    if (product.isOrganic) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(7.dp),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Eco,
                                    contentDescription = "Organic",
                                    tint = extras.discountBadgeText,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "Organic",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = extras.discountBadgeText
                                )
                            }
                        }
                    }
                }

                // Top-right bouncy 3D Wishlist Medallion
                Surface(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(34.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                        .testTag("wishlist_btn_${product.id}"),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                            tint = if (isWishlisted) extras.coralBadge else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom-left ETA frosted pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = extras.saffron,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = product.category.etaLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Spacer(Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = extras.starAmber,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (userRating != null) "${product.rating} · You: ${userRating}★" else "${product.rating} (${product.ratingCount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(7.dp))

            // Interactive Weight / Variant Selector Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(end = 2.dp)
            ) {
                itemsIndexed(product.variants) { idx, itemVariant ->
                    val selected = idx == safeIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                            .border(
                                width = if (selected) 1.3.dp else 0.8.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else extras.cardBorder,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { onSelectVariant(idx) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = itemVariant.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (variant.mrp > variant.price) {
                        Text(
                            text = "₹${variant.mrp}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun CartQuantityControl(
    quantity: Int,
    productId: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    AnimatedContent(
        targetState = quantity > 0,
        transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
        label = "cart_stepper_$productId",
        modifier = modifier
    ) { inCart ->
        if (!inCart) {
            Surface(
                onClick = onIncrement,
                modifier = Modifier
                    .height(36.dp)
                    .shadow(4.dp, RoundedCornerShape(11.dp), spotColor = extras.cardShadowSpot)
                    .testTag("add_btn_$productId"),
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ADD",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add to cart",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .shadow(6.dp, RoundedCornerShape(11.dp), spotColor = MaterialTheme.colorScheme.primary)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.horizontalGradient(listOf(extras.headerTop, extras.headerBottom))
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 30.dp, height = 36.dp)
                            .clickable(onClick = onDecrement)
                            .testTag("dec_btn_$productId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Decrease quantity",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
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
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 30.dp, height = 36.dp)
                            .clickable(onClick = onIncrement)
                            .testTag("inc_btn_$productId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Increase quantity",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FlashDealCard(
    product: GroceryProduct,
    cartQuantity: Int,
    onAddOrIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    val variant = product.variants.first()

    Holographic4DCard(
        onClick = onClick,
        modifier = modifier
            .width(158.dp)
            .testTag("flash_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        elevation = 9.dp,
        borderColor = extras.saffron.copy(alpha = 0.6f),
        tiltIntensity = 1.0f,
        shimmerIntensity = 0.26f
    ) {
        Column(modifier = Modifier.padding(9.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
            ) {
                ProductStudioArtwork(
                    artKey = product.artKey,
                    modifier = Modifier.matchParentSize(),
                    isAnimated = true
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .shadow(4.dp, RoundedCornerShape(7.dp), spotColor = extras.coralBadge)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(listOf(extras.coralBadge, Color(0xFFFF6B4A)))
                        )
                        .glossyShimmerSweep(durationMillis = 2200, shimmerAlpha = 0.34f)
                ) {
                    Text(
                        text = "${variant.discountPercent}% OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                    )
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = variant.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "₹${variant.price}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "₹${variant.mrp}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CartQuantityControl(
                    quantity = cartQuantity,
                    productId = "flash_${product.id}",
                    onIncrement = onAddOrIncrement,
                    onDecrement = onDecrement
                )
            }
        }
    }
}
