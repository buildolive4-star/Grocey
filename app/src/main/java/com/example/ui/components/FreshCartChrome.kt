package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PromoCoupon
import com.example.ui.MainTab
import com.example.ui.theme.LocalQuickKartExtras

/**
 * Glossy 3D Organic-Green Header Backdrop matching Pages 1–7.
 */
@Composable
fun FreshCartEmeraldBackdrop(
    modifier: Modifier = Modifier,
    bottomCornerRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = bottomCornerRadius,
                    bottomEnd = bottomCornerRadius
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF045F11),
                        Color(0xFF0C8E1D),
                        Color(0xFF28C335)
                    )
                )
            )
    ) {
        Header4DAtmosphere(modifier = Modifier.matchParentSize())
        // Subtle sunlit leaf glow highlight on edges
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55B8FF4D), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.85f),
                    radius = size.width * 0.35f
                ),
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.92f, size.height * 0.85f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x44A8FF52), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.9f),
                    radius = size.width * 0.30f
                ),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.08f, size.height * 0.9f)
            )
        }
        content()
    }
}

/**
 * Top FreshCart Brand Row matching Pages 1–6:
 * - 3D Shopping Cart Sticker + FreshCart (white + sunlit yellow) + "Freshness at Your Doorstep" + swoosh
 * - Glossy circular Notification Bell (with red 3 badge) OR glossy Search orb
 * - Circular Avatar medallion with green verified checkmark badge
 */
@Composable
fun FreshCartTopBarRow(
    userInitials: String,
    notificationCount: Int = 3,
    showSearchOrbInsteadOfBell: Boolean = false,
    onActionOrbClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand lockup with user-provided FreshCart 3D Logo sticker
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Floating3DBob(amplitudeDp = 2.5f, durationMillis = 3000) {
                Image(
                    painter = painterResource(id = R.drawable.stk_freshcart_logo),
                    contentDescription = "FreshCart logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
            }
            Spacer(Modifier.width(7.dp))
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        ) { append("Fresh") }
                        withStyle(
                            SpanStyle(
                                color = Color(0xFFFFEA38),
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        ) { append("Cart") }
                    },
                    fontSize = 23.sp,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1
                )
                Column {
                    Text(
                        text = "Freshness at Your Doorstep",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 10.5.sp
                        ),
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Signature yellow curved swoosh underline
                    Canvas(
                        modifier = Modifier
                            .width(120.dp)
                            .height(5.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(2f, size.height * 0.7f)
                            quadraticTo(
                                size.width * 0.55f,
                                0f,
                                size.width - 2f,
                                size.height * 0.5f
                            )
                        }
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0x00FFE838), Color(0xFFFFE838), Color(0xFF9DF84B))
                            ),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Right orbs: Bell / Search + Verified Avatar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(42.dp)
                    .clickable(onClick = onActionOrbClick)
                    .testTag(if (showSearchOrbInsteadOfBell) "header_search_orb" else "header_notif_orb"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(6.dp, CircleShape, spotColor = Color(0xFF033D0B))
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF39DE46), Color(0xFF0B8A1D), Color(0xFF045611))
                            )
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showSearchOrbInsteadOfBell) Icons.Filled.Search else Icons.Filled.Notifications,
                        contentDescription = if (showSearchOrbInsteadOfBell) "Search" else "Notifications",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                if (!showSearchOrbInsteadOfBell && notificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(19.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFFFF2436))
                            .border(1.2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = notificationCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            // Circular Avatar with green verified check
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clickable(onClick = onAvatarClick)
                    .testTag("header_avatar_btn"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .shadow(6.dp, CircleShape, spotColor = Color(0xFF033D0B))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFE57F), Color(0xFF17A834), Color(0xFF0A6B1B))
                            )
                        )
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitials,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1ED634))
                        .border(1.4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Verified member",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Signature 3D Gel-Glossy Dark Green Pill Button matching Pages 1–7.
 */
@Composable
fun GlossyGreenPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    showArrow: Boolean = false,
    height: Dp = 42.dp,
    horizontalPadding: Dp = 16.dp,
    fontSizeSp: Float = 13.5f,
    testTagName: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glossy_green_btn_scale"
    )

    Box(
        modifier = modifier
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .shadow(
                elevation = if (pressed) 3.dp else 8.dp,
                shape = CircleShape,
                spotColor = Color(0xFF0B8F1E),
                ambientColor = Color(0xFF28D63C)
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF39E344),
                        Color(0xFF109E20),
                        Color(0xFF045E11)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.72f), Color(0xFF7AF582).copy(alpha = 0.45f))
                ),
                shape = CircleShape
            )
            .drawBehind {
                // Top inner glass specular highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    ),
                    topLeft = Offset(size.width * 0.06f, 2f),
                    size = Size(size.width * 0.88f, size.height * 0.44f),
                    cornerRadius = CornerRadius(size.height * 0.4f, size.height * 0.4f)
                )
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSizeSp.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            if (showArrow) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Signature 3D Gel-Glossy Sunlit Yellow Pill Button matching Pages 1, 2, 5 ("Shop Now →", "Book Now →", "Track Order →").
 */
@Composable
fun GlossyYellowPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    horizontalPadding: Dp = 14.dp,
    testTagName: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glossy_yellow_btn_scale"
    )

    Box(
        modifier = modifier
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .shadow(
                elevation = if (pressed) 2.dp else 7.dp,
                shape = CircleShape,
                spotColor = Color(0xFFD98B00)
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF275),
                        Color(0xFFFFCC14),
                        Color(0xFFF09800)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                color = Color.White.copy(alpha = 0.78f),
                shape = CircleShape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 12.5.sp
                ),
                color = Color(0xFF0A3A0E),
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color(0xFF0A3A0E),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Floating Curved White Pill Bottom Nav Bar matching Pages 1–7,
 * with safe navigationBarsPadding() and glowing lime-green active orb!
 */
@Composable
fun FloatingFreshCartBottomBar(
    currentTab: MainTab,
    cartCount: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        Triple(MainTab.HOME, "Home", Icons.Filled.Home to Icons.Outlined.Home),
        Triple(MainTab.CATEGORIES, "Categories", Icons.Filled.GridView to Icons.Outlined.GridView),
        Triple(MainTab.ORDERS, "Orders", Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong),
        Triple(MainTab.CART, "Cart", Icons.Filled.ShoppingCart to Icons.Outlined.ShoppingCart),
        Triple(MainTab.ACCOUNT, "Account", Icons.Filled.Person to Icons.Outlined.Person)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        Color(0x3820C436),
                        Color(0x660B8C1B)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    spotColor = Color(0xFF0B8C1B),
                    ambientColor = Color(0xFF39D948)
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.3.dp, Color(0xFFD0F0D5))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { (tab, label, icons) ->
                    val selected = currentTab == tab
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "float_nav_${tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (selected) {
                                    Modifier
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = RoundedCornerShape(24.dp),
                                            spotColor = Color(0xFF56EE3D)
                                        )
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xFFD8FF9E),
                                                    Color(0xFF8EF44C),
                                                    Color(0xFF49D632)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.85f),
                                            RoundedCornerShape(24.dp)
                                        )
                                } else Modifier
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("nav_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label,
                                    tint = if (selected) Color(0xFF044A0D)
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(23.dp)
                                )
                                if (tab == MainTab.CART && cartCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 8.dp, y = (-5).dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFF2436))
                                            .border(1.2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (cartCount > 9) "9+" else cartCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.5.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                color = if (selected) Color(0xFF044A0D)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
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
 * Decorative 3D Sticker badge helper for crisp rendering with subtle float motion.
 */
@Composable
fun Sticker3DImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    floating: Boolean = false
) {
    if (floating) {
        Floating3DBob(amplitudeDp = 3.5f, durationMillis = 3200) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier
            )
        }
    } else {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    }
}

/**
 * Interactive Offers & Alerts Sheet triggered by the header Notification Bell ("3").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsOffersSheet(
    coupons: List<PromoCoupon>,
    onApplyCoupon: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val stickerIcons = listOf(
        R.drawable.stk_gift_discount,
        R.drawable.stk_special_offer,
        R.drawable.stk_15min_courier
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Sticker3DImage(
                    resId = R.drawable.stk_promo_megaphone,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    floating = true
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "FreshCart Alerts & Offers",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = "Tap any offer to auto-apply in your cart!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            coupons.forEachIndexed { idx, coupon ->
                Surface(
                    onClick = {
                        onApplyCoupon(coupon.code)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, extras.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Sticker3DImage(
                            resId = stickerIcons[idx % stickerIcons.size],
                            contentDescription = null,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = coupon.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = coupon.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "CODE: ${coupon.code}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        GlossyGreenPillButton(
                            text = "Apply",
                            onClick = {
                                onApplyCoupon(coupon.code)
                                onDismiss()
                            },
                            height = 34.dp,
                            horizontalPadding = 14.dp,
                            fontSizeSp = 12f
                        )
                    }
                }
            }
        }
    }
}
