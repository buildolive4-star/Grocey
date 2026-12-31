package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.AddressDoc
import com.example.data.firebase.CartItemDoc
import com.example.data.firebase.CouponDoc
import com.example.ui.CartSummary
import com.example.ui.CheckoutDeliveryData
import com.example.ui.components.Floating3DSticker
import com.example.ui.components.ProductMediaThumbnail
import com.example.ui.components.QuantityStepperPill
import com.example.ui.components.ThreeDCard
import com.example.ui.theme.LocalQuickKartExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartScreen(
    cartSummary: CartSummary,
    coupons: List<CouponDoc>,
    selectedAddress: AddressDoc?,
    defaultCustomerName: String,
    isBusy: Boolean,
    onUpdateQuantity: (CartItemDoc, Int) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onOpenAddressSheet: () -> Unit,
    onPlaceOrder: (CheckoutDeliveryData) -> Unit,
    onStartShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalQuickKartExtras.current
    var couponInput by remember { mutableStateOf("") }
    var selectedSlot by remember { mutableStateOf("Express · 12–18 mins") }

    // Mandatory Customer Delivery Details Form State
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var fullAddress by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var deliveryNotes by remember { mutableStateOf("") }
    var showValidationErrors by remember { mutableStateOf(false) }
    var lastAppliedAddressId by remember { mutableStateOf<String?>(null) }

    // Pre-fill and sync whenever customer picks or saves a different address (including Current Location)
    LaunchedEffect(selectedAddress?.id, defaultCustomerName) {
        if (fullName.isBlank()) {
            fullName = selectedAddress?.recipientName?.takeIf { it.isNotBlank() }
                ?: defaultCustomerName.takeUnless { it == "QuickKart User" || it == "QuickKart Customer" }
                ?: ""
        }
        if (phoneNumber.isBlank() && !selectedAddress?.phoneNumber.isNullOrBlank()) {
            phoneNumber = selectedAddress?.phoneNumber.orEmpty().filter { it.isDigit() }.take(10)
        }
        if (selectedAddress != null && selectedAddress.id != lastAppliedAddressId) {
            lastAppliedAddressId = selectedAddress.id
            fullAddress = selectedAddress.addressLine
            landmark = selectedAddress.landmark
            pincode = selectedAddress.pincode.filter { it.isDigit() }.take(6)
            if (!selectedAddress.recipientName.isNullOrBlank()) {
                fullName = selectedAddress.recipientName
            }
            if (!selectedAddress.phoneNumber.isNullOrBlank()) {
                phoneNumber = selectedAddress.phoneNumber.filter { it.isDigit() }.take(10)
            }
            if (!selectedAddress.deliveryNotes.isNullOrBlank()) {
                deliveryNotes = selectedAddress.deliveryNotes
            }
        }
    }

    val nameValid = fullName.trim().length >= 2
    val phoneValid = phoneNumber.filter { it.isDigit() }.length == 10
    val addressValid = fullAddress.trim().length >= 8
    val landmarkValid = landmark.trim().length >= 3
    val pincodeValid = pincode.filter { it.isDigit() }.length == 6
    val completedCount = listOf(nameValid, phoneValid, addressValid, landmarkValid, pincodeValid).count { it }
    val isCheckoutProfileReady = completedCount == 5

    if (cartSummary.items.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Floating3DSticker(
                drawableRes = R.drawable.stk_shopping_cart,
                contentDescription = "Empty Cart",
                modifier = Modifier.size(124.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Your cart is empty",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Add farm-fresh veggies, dairy, fruits, or hot food to get started.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onStartShopping,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_cart_shop_btn")
            ) {
                Text("Start Shopping", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "cart_title") {
            Text(
                text = "3D Express Checkout (${cartSummary.totalItemCount} items)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Free Delivery Progress Bar
        item(key = "free_delivery_meter") {
            ThreeDCard(
                shape = RoundedCornerShape(16.dp),
                surfaceColor = extras.savingsGreenBg,
                ledgeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                depthDp = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val progress = ((199 - cartSummary.freeDeliveryRemaining).coerceAtLeast(0) / 199f).coerceIn(0f, 1f)
                    Text(
                        text = if (cartSummary.freeDeliveryRemaining == 0) {
                            "Unlocked FREE Express Delivery!"
                        } else {
                            "Add ₹${cartSummary.freeDeliveryRemaining} more for FREE Delivery"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = extras.savingsGreenText
                    )
                    Spacer(Modifier.height(7.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Cart Items List
        items(cartSummary.items, key = { it.id }) { item ->
            ThreeDCard(
                shape = RoundedCornerShape(16.dp),
                depthDp = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductMediaThumbnail(
                        imageUrl = item.imageUrl,
                        artKey = item.artKeyEnum,
                        contentDescription = item.productName,
                        modifier = Modifier.size(62.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.productName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.unitLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "₹${item.lineTotal}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (item.lineMrp > item.lineTotal) {
                                Text(
                                    text = "₹${item.lineMrp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                    QuantityStepperPill(
                        quantity = item.quantity.toInt(),
                        onIncrement = { onUpdateQuantity(item, 1) },
                        onDecrement = { onUpdateQuantity(item, -1) },
                        testTagPrefix = "cart_${item.id}"
                    )
                }
            }
        }

        // MANDATORY CUSTOMER DELIVERY PROFILE GATE (Name, Phone, Address, Landmark, Pincode, Important Instructions)
        item(key = "mandatory_customer_details") {
            ThreeDCard(
                shape = RoundedCornerShape(20.dp),
                surfaceColor = MaterialTheme.colorScheme.surface,
                ledgeColor = if (isCheckoutProfileReady) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                } else {
                    extras.saffron.copy(alpha = 0.4f)
                },
                borderColor = if (isCheckoutProfileReady) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                } else {
                    extras.saffron.copy(alpha = 0.65f)
                },
                depthDp = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isCheckoutProfileReady) Icons.Filled.VerifiedUser else Icons.Filled.Info,
                                contentDescription = null,
                                tint = if (isCheckoutProfileReady) MaterialTheme.colorScheme.primary else extras.saffron,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Customer Delivery Details *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Required before placing Cash on Delivery order",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = onOpenAddressSheet,
                            modifier = Modifier.testTag("cart_address_picker_btn")
                        ) {
                            Text("Change / GPS", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Live Completion Status Pill
                    AnimatedContent(
                        targetState = isCheckoutProfileReady,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "profile_ready_badge"
                    ) { ready ->
                        Surface(
                            color = if (ready) extras.savingsGreenBg else extras.saffronSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (ready) Icons.Filled.CheckCircle else Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = if (ready) extras.savingsGreenText else extras.onSaffronSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (ready) {
                                        "All 5 details verified — COD Checkout Unlocked!"
                                    } else {
                                        "Fill Name, Mobile No., Address, Landmark & Pincode ($completedCount/5 done)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ready) extras.savingsGreenText else extras.onSaffronSoft
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it.take(80) },
                        label = { Text("Receiver Full Name *") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        isError = showValidationErrors && !nameValid,
                        supportingText = if (showValidationErrors && !nameValid) {
                            { Text("Enter your full name (min 2 letters)") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input")
                    )

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { input -> phoneNumber = input.filter { it.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile Number *") },
                        prefix = { Text("+91 ") },
                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = showValidationErrors && !phoneValid,
                        supportingText = if (showValidationErrors && !phoneValid) {
                            { Text("Enter a valid 10-digit mobile number for rider calls") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input")
                    )

                    OutlinedTextField(
                        value = fullAddress,
                        onValueChange = { fullAddress = it.take(220) },
                        label = { Text("House / Flat No., Building & Street Address *") },
                        leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        isError = showValidationErrors && !addressValid,
                        supportingText = if (showValidationErrors && !addressValid) {
                            { Text("Enter complete address (min 8 characters)") }
                        } else null,
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_address_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { landmark = it.take(100) },
                            label = { Text("Landmark *") },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                            isError = showValidationErrors && !landmarkValid,
                            supportingText = if (showValidationErrors && !landmarkValid) {
                                { Text("Required") }
                            } else null,
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("checkout_landmark_input")
                        )
                        OutlinedTextField(
                            value = pincode,
                            onValueChange = { input -> pincode = input.filter { it.isDigit() }.take(6) },
                            label = { Text("Pincode *") },
                            leadingIcon = { Icon(Icons.Filled.PinDrop, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = showValidationErrors && !pincodeValid,
                            supportingText = if (showValidationErrors && !pincodeValid) {
                                { Text("6 digits") }
                            } else null,
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_pincode_input")
                        )
                    }

                    Text(
                        text = "Important Delivery Instructions (Quick Tap)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Call before reaching",
                            "Leave at gate",
                            "Ring bell twice",
                            "Bring ₹500 change"
                        ).forEach { tip ->
                            FilterChip(
                                selected = deliveryNotes.contains(tip, ignoreCase = true),
                                onClick = {
                                    deliveryNotes = if (deliveryNotes.contains(tip, ignoreCase = true)) {
                                        deliveryNotes.replace(tip, "", ignoreCase = true)
                                            .replace("·", "")
                                            .trim()
                                    } else {
                                        if (deliveryNotes.isBlank()) tip else "$deliveryNotes · $tip"
                                    }.take(200)
                                },
                                label = { Text(tip, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = deliveryNotes,
                        onValueChange = { deliveryNotes = it.take(200) },
                        label = { Text("Important Notes for Rider (Optional)") },
                        placeholder = { Text("Floor no., gate code, alternate contact…") },
                        leadingIcon = { Icon(Icons.Filled.Notes, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_notes_input")
                    )

                    HorizontalDivider()

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delivery Speed", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Express · 12–18 mins", "Evening · 6–8 PM").forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text(slot, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Coupon Section
        item(key = "coupon_section") {
            ThreeDCard(
                shape = RoundedCornerShape(16.dp),
                depthDp = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalOffer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Apply Promo Coupon",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (cartSummary.appliedCoupon != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${cartSummary.appliedCoupon.code} applied · Saved ₹${cartSummary.couponDiscount}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = onRemoveCoupon) {
                                Text("Remove")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = couponInput,
                                onValueChange = { couponInput = it.uppercase() },
                                placeholder = { Text("Enter code (e.g. FIRST50)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onApplyCoupon(couponInput)
                                    couponInput = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Apply")
                            }
                        }
                        if (coupons.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                coupons.take(3).forEach { cp ->
                                    OutlinedButton(
                                        onClick = { onApplyCoupon(cp.code) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(cp.code, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cash on Delivery Only Card + Bill Summary + Gated Place Order Button
        item(key = "bill_summary") {
            ThreeDCard(
                shape = RoundedCornerShape(20.dp),
                depthDp = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = extras.savingsGreenBg,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Floating3DSticker(
                                drawableRes = R.drawable.stk_secure_payment,
                                contentDescription = "Cash on Delivery",
                                floatAmplitudeDp = 3f,
                                swayDegrees = 5f,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Payments,
                                        contentDescription = null,
                                        tint = extras.savingsGreenText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Cash on Delivery (COD Only)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = extras.savingsGreenText
                                    )
                                }
                                Text(
                                    text = "Pay cash comfortably at your doorstep after checking your items.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.savingsGreenText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Bill Summary",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    BillRow("Item Total", "₹${cartSummary.itemSubtotal}")
                    if (cartSummary.productSavings > 0) {
                        BillRow("MRP Savings", "-₹${cartSummary.productSavings}", highlight = true)
                    }
                    if (cartSummary.couponDiscount > 0) {
                        BillRow("Coupon Discount", "-₹${cartSummary.couponDiscount}", highlight = true)
                    }
                    BillRow(
                        "Delivery Fee",
                        if (cartSummary.deliveryFee == 0) "FREE" else "₹${cartSummary.deliveryFee}",
                        highlight = cartSummary.deliveryFee == 0
                    )
                    BillRow("Handling Charge", "₹${cartSummary.handlingFee}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("COD To Pay", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "₹${cartSummary.grandTotal}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (!isCheckoutProfileReady) {
                                showValidationErrors = true
                            } else {
                                onPlaceOrder(
                                    CheckoutDeliveryData(
                                        fullName = fullName.trim(),
                                        phoneNumber = phoneNumber.filter { it.isDigit() },
                                        fullAddress = fullAddress.trim(),
                                        landmark = landmark.trim(),
                                        pincode = pincode.filter { it.isDigit() },
                                        deliveryNotes = deliveryNotes.trim(),
                                        deliverySlot = selectedSlot
                                    )
                                )
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCheckoutProfileReady) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = if (isCheckoutProfileReady) {
                                    "Confirm COD Order · ₹${cartSummary.grandTotal}"
                                } else {
                                    "Complete Details ($completedCount/5) to Order"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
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
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
