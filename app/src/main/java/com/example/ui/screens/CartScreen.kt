package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AddressEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.PromoCoupon
import com.example.ui.CartPricingSummary
import com.example.ui.components.CartQuantityControl
import com.example.ui.components.FreshCartEmeraldBackdrop
import com.example.ui.components.FreshCartTopBarRow
import com.example.ui.components.GlossyGreenPillButton
import com.example.ui.components.Holographic4DCard
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.Sticker3DImage
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun CartScreen(
    cartItems: List<CartItemDetail>,
    pricing: CartPricingSummary,
    coupons: List<PromoCoupon>,
    quickAddSuggestions: List<GroceryProduct>,
    wishlistIds: Set<String>,
    activeAddress: AddressEntity?,
    userInitials: String,
    selectedTip: Int,
    selectedInstruction: String,
    selectedPaymentMethod: String,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onSelectTip: (Int) -> Unit,
    onSelectInstruction: (String) -> Unit,
    onSelectPayment: (String) -> Unit,
    onChangeAddress: () -> Unit,
    onPlaceOrder: () -> Unit,
    onStartShopping: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAccountTab: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    var couponInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Page 3 Exact FreshCart Glossy Emerald Header + "Your Cart"
        FreshCartEmeraldBackdrop(bottomCornerRadius = 28.dp) {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                FreshCartTopBarRow(
                    userInitials = userInitials,
                    notificationCount = 3,
                    onActionOrbClick = onOpenNotifications,
                    onAvatarClick = onOpenAccountTab
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFA8FF52))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Your Cart",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                            Text(
                                text = if (cartItems.isEmpty()) "Your basket is empty"
                                else "${pricing.itemCount} item(s) · Express delivery in 12–18 mins",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    if (pricing.totalSavings > 0) {
                        Surface(
                            color = Color(0xFFFFEA38),
                            shape = CircleShape,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = "Saving ₹${pricing.totalSavings}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFF0A470E),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        if (cartItems.isEmpty()) {
            // Page 3 Exact Empty Cart Layout + Green Leaf Ribbon + Quick-Add Daily Essentials!
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "page3_empty_hero_card") {
                    Holographic4DCard(
                        shape = RoundedCornerShape(26.dp),
                        elevation = 10.dp,
                        borderColor = Color(0xFFBCEEB8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: 3D Shopping Cart Sticker (Page 3!)
                            Sticker3DImage(
                                resId = R.drawable.stk_shopping_cart,
                                contentDescription = "Empty shopping cart",
                                floating = true,
                                modifier = Modifier
                                    .width(136.dp)
                                    .height(148.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            // Right: "Your cart is empty" + yellow swoosh + description + glossy green button
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Your cart is",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF084C12),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "empty",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = Color(0xFF074710),
                                    textAlign = TextAlign.Center
                                )
                                Canvas(
                                    modifier = Modifier
                                        .width(88.dp)
                                        .height(6.dp)
                                ) {
                                    val p = Path().apply {
                                        moveTo(2f, size.height * 0.7f)
                                        quadraticTo(size.width * 0.5f, 0f, size.width - 2f, size.height * 0.6f)
                                    }
                                    drawPath(
                                        path = p,
                                        color = Color(0xFFFFD600),
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Add farm-fresh vegetables, fruits, dairy, or hot meals and get them delivered in minutes!",
                                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                GlossyGreenPillButton(
                                    text = "Start Shopping",
                                    leadingIcon = Icons.Filled.ShoppingCart,
                                    showArrow = true,
                                    onClick = onStartShopping,
                                    height = 40.dp,
                                    horizontalPadding = 14.dp,
                                    fontSizeSp = 12f,
                                    testTagName = "start_shopping_btn"
                                )
                            }
                        }
                    }
                }

                // Page 3 Exact Green Leaf Ribbon "Quick-Add Daily Essentials" + "View All →"
                item(key = "page3_quick_add_section") {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .shadow(6.dp, RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp))
                                    .clip(RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF0B851B), Color(0xFF28C434)))
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Eco,
                                        contentDescription = null,
                                        tint = Color(0xFFFFEA38),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                                                append("Quick-Add ")
                                            }
                                            withStyle(SpanStyle(color = Color(0xFFFFEA38), fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)) {
                                                append("Daily Essentials")
                                            }
                                        },
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Surface(
                                onClick = onStartShopping,
                                shape = CircleShape,
                                color = Color(0xFFD9F9C3),
                                border = BorderStroke(1.dp, Color(0xFF6CD64F))
                            ) {
                                Text(
                                    text = "View All →",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF0A5C14),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(quickAddSuggestions, key = { "empty_sug_${it.id}" }) { prod ->
                                val v = prod.variants.first()
                                val wishlisted = wishlistIds.contains(prod.id)
                                Holographic4DCard(
                                    shape = RoundedCornerShape(20.dp),
                                    elevation = 7.dp,
                                    modifier = Modifier.width(146.dp)
                                ) {
                                    Column(modifier = Modifier.padding(9.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(86.dp)
                                        ) {
                                            ProductStudioArtwork(
                                                artKey = prod.artKey,
                                                modifier = Modifier.matchParentSize()
                                            )
                                            // Page 3 top-left green Fresh / Organic pill
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF1BB82B))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (prod.isOrganic) "Organic" else "Fresh",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.sp
                                                    ),
                                                    color = Color.White
                                                )
                                            }
                                            Surface(
                                                onClick = { onToggleWishlist(prod.id) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(26.dp),
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.94f),
                                                shadowElevation = 2.dp
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (wishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                        contentDescription = "Wishlist",
                                                        tint = if (wishlisted) extras.coralBadge else Color(0xFF28422F),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(7.dp))
                                        Text(
                                            text = prod.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${v.label} · ₹${v.price}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        // Page 3 exact wide soft-green "🛒 ADD +" pill button
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.verticalGradient(listOf(Color(0xFFE9FFD9), Color(0xFFCFF6B8)))
                                                )
                                                .border(1.2.dp, Color(0xFF23B833), CircleShape)
                                                .clickable { onUpdateCart(prod.id, v.label, 1) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.ShoppingCart,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0A6E17),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "ADD +",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                                    color = Color(0xFF0A6E17)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Populated Interactive Cart decorated with User 3D Stickers
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp, 12.dp, 14.dp, 128.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                // Free Delivery Progress Card with 15-Min Courier Sticker
                item(key = "free_delivery_bar") {
                    Holographic4DCard(shape = RoundedCornerShape(18.dp), elevation = 6.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Sticker3DImage(
                                resId = R.drawable.stk_15min_courier,
                                contentDescription = null,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (pricing.deliveryFee == 0) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = if (pricing.deliveryFee == 0) MaterialTheme.colorScheme.primary else extras.saffron,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (pricing.deliveryFee == 0) "FREE Express Delivery unlocked!"
                                        else "Add ₹${pricing.freeDeliveryRemaining} more for FREE delivery",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (pricing.deliveryFee == 0) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.height(7.dp))
                                LinearProgressIndicator(
                                    progress = {
                                        if (pricing.deliveryFee == 0) 1f
                                        else (pricing.subtotal / 199f).coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape),
                                    color = Color(0xFF15B526),
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }
                        }
                    }
                }

                // Cart Line Items
                item(key = "items_card") {
                    Holographic4DCard(shape = RoundedCornerShape(20.dp), elevation = 7.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            cartItems.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductStudioArtwork(
                                        artKey = item.product.artKey,
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.product.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.variant.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "₹${item.lineTotal}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black)
                                            )
                                            if (item.lineMrp > item.lineTotal) {
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "₹${item.lineMrp}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        textDecoration = TextDecoration.LineThrough
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    CartQuantityControl(
                                        quantity = item.quantity,
                                        productId = "cart_${item.product.id}_${item.variant.label}",
                                        onIncrement = { onUpdateCart(item.product.id, item.variant.label, 1) },
                                        onDecrement = { onUpdateCart(item.product.id, item.variant.label, -1) }
                                    )
                                }
                                if (idx < cartItems.lastIndex) {
                                    HorizontalDivider(color = extras.cardBorder)
                                }
                            }
                        }
                    }
                }

                // Coupons Section decorated with Coupon 3D Sticker
                item(key = "coupons_card") {
                    Holographic4DCard(shape = RoundedCornerShape(20.dp), elevation = 7.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Sticker3DImage(
                                    resId = R.drawable.stk_coupon_discount,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Apply Promo Coupon",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            if (pricing.appliedCoupon != null) {
                                Surface(
                                    color = extras.savingsGreenBg,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${pricing.appliedCoupon.code} Applied!",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = extras.savingsGreenText
                                            )
                                            Text(
                                                text = if (pricing.appliedCoupon.freeDeliveryOnly) "Free delivery unlocked"
                                                else "You saved ₹${pricing.couponDiscount} with this code",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extras.savingsGreenText
                                            )
                                        }
                                        IconButton(onClick = onRemoveCoupon) {
                                            Icon(Icons.Filled.Close, contentDescription = "Remove coupon", tint = extras.savingsGreenText)
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it.uppercase() },
                                        placeholder = { Text("FIRST50 / FRESH20") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coupon_input")
                                    )
                                    GlossyGreenPillButton(
                                        text = "Apply",
                                        onClick = {
                                            if (couponInput.isNotBlank()) {
                                                onApplyCoupon(couponInput)
                                                couponInput = ""
                                            }
                                        },
                                        height = 48.dp,
                                        testTagName = "apply_coupon_btn"
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(coupons, key = { it.code }) { c ->
                                    val eligible = pricing.subtotal >= c.minOrder
                                    Surface(
                                        onClick = { onApplyCoupon(c.code) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (eligible) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (eligible) MaterialTheme.colorScheme.primary else extras.cardBorder
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                                            Text(
                                                text = c.code,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = c.description,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery Address + Instructions + Tip with Map Pin Sticker
                item(key = "delivery_prefs") {
                    Holographic4DCard(shape = RoundedCornerShape(20.dp), elevation = 7.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Sticker3DImage(
                                        resId = R.drawable.stk_home_map_pin,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Delivering to ${activeAddress?.label ?: "Home"}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = activeAddress?.let { "${it.houseAndStreet}, ${it.cityAndPincode}" }
                                                ?: "Select delivery address",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onChangeAddress)
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                            Text("Delivery Instructions", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(5.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Leave at door", "Don't ring bell", "Call on arrival", "Hand to security")) { instr ->
                                    FilterChip(
                                        selected = selectedInstruction == instr,
                                        onClick = { onSelectInstruction(instr) },
                                        label = { Text(instr, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text("Tip your delivery partner", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0, 10, 20, 30).forEach { tip ->
                                    FilterChip(
                                        selected = selectedTip == tip,
                                        onClick = { onSelectTip(tip) },
                                        label = { Text(if (tip == 0) "No Tip" else "₹$tip", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment Method with Secure Shield Sticker
                item(key = "payment_card") {
                    Holographic4DCard(shape = RoundedCornerShape(20.dp), elevation = 7.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Sticker3DImage(
                                    resId = R.drawable.stk_secure_payment,
                                    contentDescription = null,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Payment Method", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                            }
                            Spacer(Modifier.height(6.dp))
                            listOf("UPI (GPay / PhonePe)", "Cash on Delivery", "Credit / Debit Card").forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectPayment(method) }
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedPaymentMethod == method,
                                        onClick = { onSelectPayment(method) }
                                    )
                                    Icon(
                                        imageVector = if (method.contains("Card")) Icons.Filled.CreditCard else Icons.Filled.Payments,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(method, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // Bill Summary + Glossy Place Order CTA
                item(key = "bill_summary") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Sticker3DImage(
                                    resId = R.drawable.stk_wallet_rewards,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Bill Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                            }
                            BillRow("Items Total (${pricing.itemCount})", "₹${pricing.subtotal}")
                            if (pricing.mrpSavings > 0) BillRow("MRP Savings", "-₹${pricing.mrpSavings}", highlight = true)
                            if (pricing.couponDiscount > 0) BillRow("Coupon (${pricing.appliedCoupon?.code})", "-₹${pricing.couponDiscount}", highlight = true)
                            BillRow("Handling Charge", "₹${pricing.handlingFee}")
                            BillRow("Delivery Fee", if (pricing.deliveryFee == 0) "FREE" else "₹${pricing.deliveryFee}", highlight = pricing.deliveryFee == 0)
                            if (pricing.tipAmount > 0) BillRow("Delivery Partner Tip", "₹${pricing.tipAmount}")
                            HorizontalDivider(color = extras.cardBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                                Text("₹${pricing.grandTotal}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.primary)
                            }
                            if (pricing.totalSavings > 0) {
                                Surface(
                                    color = extras.savingsGreenBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Savings, contentDescription = null, tint = extras.savingsGreenText, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "You're saving ₹${pricing.totalSavings} on this order!",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = extras.savingsGreenText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    GlossyGreenPillButton(
                        text = "Place Order · ₹${pricing.grandTotal}",
                        showArrow = true,
                        onClick = onPlaceOrder,
                        height = 54.dp,
                        fontSizeSp = 15.5f,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "place_order_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
