package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AddressEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.PromoCoupon
import com.example.ui.CartPricingSummary
import com.example.ui.components.CartQuantityControl
import com.example.ui.components.Clay3DIconMedallion
import com.example.ui.components.Floating3DBob
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun CartScreen(
    cartItems: List<CartItemDetail>,
    pricing: CartPricingSummary,
    coupons: List<PromoCoupon>,
    quickAddSuggestions: List<GroceryProduct>,
    activeAddress: AddressEntity?,
    selectedTip: Int,
    selectedInstruction: String,
    selectedPaymentMethod: String,
    onUpdateCart: (String, String, Int) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onSelectTip: (Int) -> Unit,
    onSelectInstruction: (String) -> Unit,
    onSelectPayment: (String) -> Unit,
    onChangeAddress: () -> Unit,
    onPlaceOrder: () -> Unit,
    onStartShopping: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    var couponInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Emerald Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(extras.headerTop, extras.headerBottom)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Your Cart",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = if (cartItems.isEmpty()) "Your basket is empty"
                        else "${pricing.itemCount} item(s) · Express delivery in 12–18 mins",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                if (pricing.totalSavings > 0) {
                    Surface(
                        color = extras.saffron,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Saving ₹${pricing.totalSavings}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1A1400),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        if (cartItems.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp, 28.dp, 20.dp, 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Floating3DBob(amplitudeDp = 7f) {
                        Clay3DIconMedallion(
                            icon = Icons.Filled.ShoppingCart,
                            contentDescription = "Empty Cart",
                            tint = Color.White,
                            topColor = Color(0xFF34D369),
                            bottomColor = MaterialTheme.colorScheme.primary,
                            size = 98.dp,
                            iconSize = 46.dp,
                            isSelected = true
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Your cart is empty",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Add farm-fresh vegetables, fruits, dairy, or hot meals and get them delivered in minutes!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onStartShopping,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_shopping_btn")
                    ) {
                        Text("Start Shopping", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = "Quick-Add Daily Essentials",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(quickAddSuggestions, key = { "empty_sug_${it.id}" }) { prod ->
                            val v = prod.variants.first()
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.cardBorder),
                                modifier = Modifier.width(142.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    ProductStudioArtwork(
                                        artKey = prod.artKey,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = prod.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${v.label} · ₹${v.price}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { onUpdateCart(prod.id, v.label, 1) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                    ) {
                                        Text("ADD +", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 120.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Free Delivery Progress Card
                item(key = "free_delivery_bar") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (pricing.deliveryFee == 0) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = if (pricing.deliveryFee == 0) MaterialTheme.colorScheme.primary else extras.saffron,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (pricing.deliveryFee == 0)
                                        "Yay! You unlocked FREE Express Delivery!"
                                    else "Add ₹${pricing.freeDeliveryRemaining} more for FREE delivery",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (pricing.deliveryFee == 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (pricing.deliveryFee == 0) 1f
                                    else (pricing.subtotal / 199f).coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    }
                }

                // Cart Items List
                item(key = "items_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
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
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.product.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.variant.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "₹${item.lineTotal}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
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

                // Coupons Section
                item(key = "coupons_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Apply Promo Coupon",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            if (pricing.appliedCoupon != null) {
                                Surface(
                                    color = extras.savingsGreenBg,
                                    shape = RoundedCornerShape(12.dp),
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
                                                style = MaterialTheme.typography.labelLarge,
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
                                        placeholder = { Text("Enter FIRST50 / FRESH20") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coupon_input")
                                    )
                                    Button(
                                        onClick = {
                                            if (couponInput.isNotBlank()) {
                                                onApplyCoupon(couponInput)
                                                couponInput = ""
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("apply_coupon_btn")
                                    ) {
                                        Text("Apply")
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(coupons, key = { it.code }) { c ->
                                    val eligible = pricing.subtotal >= c.minOrder
                                    Surface(
                                        onClick = { onApplyCoupon(c.code) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (eligible) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (eligible) MaterialTheme.colorScheme.primary else extras.cardBorder
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                            Text(
                                                text = c.code,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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

                // Delivery Address + Instructions + Tip
                item(key = "delivery_prefs") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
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
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onChangeAddress)
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Text("Delivery Instructions", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Leave at door", "Don't ring bell", "Call on arrival", "Hand to security")) { instr ->
                                    FilterChip(
                                        selected = selectedInstruction == instr,
                                        onClick = { onSelectInstruction(instr) },
                                        label = { Text(instr, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text("Tip your delivery partner (100% goes to them)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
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

                // Payment Method
                item(key = "payment_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.height(6.dp))
                            listOf("UPI (GPay / PhonePe)", "Cash on Delivery", "Credit / Debit Card").forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectPayment(method) }
                                        .padding(vertical = 4.dp),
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

                // Bill Summary
                item(key = "bill_summary") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Bill Details", style = MaterialTheme.typography.titleMedium)
                            BillRow("Items Total (${pricing.itemCount})", "₹${pricing.subtotal}")
                            if (pricing.mrpSavings > 0) {
                                BillRow("MRP Savings", "-₹${pricing.mrpSavings}", highlight = true)
                            }
                            if (pricing.couponDiscount > 0) {
                                BillRow("Coupon (${pricing.appliedCoupon?.code})", "-₹${pricing.couponDiscount}", highlight = true)
                            }
                            BillRow("Handling Charge", "₹${pricing.handlingFee}")
                            BillRow(
                                "Delivery Fee",
                                if (pricing.deliveryFee == 0) "FREE" else "₹${pricing.deliveryFee}",
                                highlight = pricing.deliveryFee == 0
                            )
                            if (pricing.tipAmount > 0) {
                                BillRow("Delivery Partner Tip", "₹${pricing.tipAmount}")
                            }
                            HorizontalDivider(color = extras.cardBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                                Text("₹${pricing.grandTotal}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                            }

                            if (pricing.totalSavings > 0) {
                                Surface(
                                    color = extras.savingsGreenBg,
                                    shape = RoundedCornerShape(10.dp),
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

                    Button(
                        onClick = onPlaceOrder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = "Place Order · ₹${pricing.grandTotal}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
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
