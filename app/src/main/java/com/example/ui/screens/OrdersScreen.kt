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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.OrderEntity
import com.example.data.local.ServiceBookingEntity
import com.example.data.repository.QuickKartRepository
import com.example.ui.components.FreshCartEmeraldBackdrop
import com.example.ui.components.FreshCartTopBarRow
import com.example.ui.components.GlossyGreenPillButton
import com.example.ui.components.Holographic4DCard
import com.example.ui.components.Sticker3DImage
import com.example.ui.components.gentlePulseScale
import com.example.ui.theme.LocalQuickKartExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<OrderEntity>,
    serviceBookings: List<ServiceBookingEntity>,
    userInitials: String,
    onAdvanceOrderStatus: (OrderEntity) -> Unit,
    onReorder: (OrderEntity) -> Unit,
    onCancelServiceBooking: (Long) -> Unit,
    onStartShopping: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAccountTab: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    var selectedSegment by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Page 6 Exact FreshCart Glossy Emerald Header + "My Orders & Bookings"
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
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Sticker3DImage(
                        resId = R.drawable.stk_schedule_calendar,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) {
                                    append("My ")
                                }
                                withStyle(SpanStyle(color = Color(0xFFFFEA38), fontWeight = FontWeight.Black)) {
                                    append("Orders & Bookings")
                                }
                            },
                            fontSize = 21.sp
                        )
                        Text(
                            text = "${orders.size} Grocery Order(s)  ·  ${serviceBookings.size} Service Booking(s)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Page 6 Exact Glossy Capsule Segmented Switcher
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .shadow(7.dp, CircleShape, spotColor = extras.cardShadowSpot),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extras.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                SegmentPillTab(
                    label = "Grocery Orders (${orders.size})",
                    icon = Icons.Filled.ShoppingCart,
                    selected = selectedSegment == 0,
                    onClick = { selectedSegment = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_grocery_orders")
                )
                Spacer(Modifier.width(4.dp))
                SegmentPillTab(
                    label = "Services (${serviceBookings.size})",
                    icon = Icons.Filled.Build,
                    selected = selectedSegment == 1,
                    onClick = { selectedSegment = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_service_bookings")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp, 2.dp, 14.dp, 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedSegment == 0) {
                if (orders.isEmpty()) {
                    item(key = "page6_empty_grocery") {
                        Page6EmptyOrdersCard(
                            stickerRes = R.drawable.stk_fresh_basket,
                            title = "No Grocery Orders Yet!",
                            subtitle = "Place your first FreshCart order and track live 15-minute delivery right here!",
                            ctaText = "Browse Fresh Store",
                            onCta = onStartShopping
                        )
                    }
                } else {
                    items(orders, key = { "ord_${it.id}" }) { order ->
                        OrderTrackingCard(
                            order = order,
                            onAdvanceStatus = { onAdvanceOrderStatus(order) },
                            onReorder = { onReorder(order) }
                        )
                    }
                }
            } else {
                if (serviceBookings.isEmpty()) {
                    item(key = "page6_empty_services") {
                        Page6EmptyOrdersCard(
                            stickerRes = R.drawable.stk_schedule_delivery,
                            title = "No Service Bookings Yet!",
                            subtitle = "Book verified home barbers, beauticians, mobile or appliance experts from Home!",
                            ctaText = "Explore Services",
                            onCta = onStartShopping
                        )
                    }
                } else {
                    items(serviceBookings, key = { "svc_${it.id}" }) { booking ->
                        ServiceBookingCard(
                            booking = booking,
                            onCancel = { onCancelServiceBooking(booking.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentPillTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier
                        .shadow(6.dp, CircleShape, spotColor = Color(0xFF0A881B))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF39E344), Color(0xFF0E9B1F), Color(0xFF045E11))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                } else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Page6EmptyOrdersCard(
    stickerRes: Int,
    title: String,
    subtitle: String,
    ctaText: String,
    onCta: () -> Unit
) {
    Holographic4DCard(
        shape = RoundedCornerShape(26.dp),
        elevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Sticker3DImage(
                resId = stickerRes,
                contentDescription = title,
                floating = true,
                modifier = Modifier.size(154.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = Color(0xFF064B11),
                textAlign = TextAlign.Center
            )
            Canvas(
                modifier = Modifier
                    .width(120.dp)
                    .height(6.dp)
            ) {
                val p = Path().apply {
                    moveTo(2f, size.height * 0.7f)
                    quadraticTo(size.width * 0.55f, 0f, size.width - 2f, size.height * 0.6f)
                }
                drawPath(
                    path = p,
                    color = Color(0xFFFFD600),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            GlossyGreenPillButton(
                text = ctaText,
                leadingIcon = Icons.Filled.ShoppingCart,
                showArrow = true,
                onClick = onCta,
                height = 48.dp,
                horizontalPadding = 24.dp,
                fontSizeSp = 14.5f
            )
            Spacer(Modifier.height(20.dp))

            // Page 6 Exact 4-Column Promise Strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFEDF9EE),
                border = BorderStroke(1.dp, Color(0xFFD0EED4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PromiseBadge(Icons.Filled.Bolt, Color(0xFFFFA000), "15 Min\nDelivery", Modifier.weight(1f))
                    PromiseBadge(Icons.Filled.VerifiedUser, Color(0xFF13A824), "Fresh &\nQuality", Modifier.weight(1f))
                    PromiseBadge(Icons.Filled.LocalOffer, Color(0xFFFFB300), "Best\nPrices", Modifier.weight(1f))
                    PromiseBadge(Icons.Filled.HeadsetMic, Color(0xFF13A824), "24×7\nSupport", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PromiseBadge(
    icon: ImageVector,
    tint: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 13.sp
            ),
            color = Color(0xFF123319),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OrderTrackingCard(
    order: OrderEntity,
    onAdvanceStatus: () -> Unit,
    onReorder: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val items = remember(order.serializedItems) { QuickKartRepository.decodeLineItems(order.serializedItems) }
    val steps = listOf("Confirmed", "Packing", "On the Way", "Delivered")
    val formattedDate = remember(order.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(order.createdAt))
    }

    Holographic4DCard(shape = RoundedCornerShape(22.dp), elevation = 8.dp) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Sticker3DImage(
                        resId = if (order.statusStep >= 3) R.drawable.stk_five_star else R.drawable.stk_15min_courier,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = order.orderNumber,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "$formattedDate · ${order.paymentMethod}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = if (order.statusStep >= 3) extras.savingsGreenBg else extras.saffronSoft,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (order.statusStep >= 3) Icons.Filled.CheckCircle else Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = if (order.statusStep >= 3) extras.savingsGreenText else extras.onSaffronSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = steps[order.statusStep.coerceIn(0, 3)],
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (order.statusStep >= 3) extras.savingsGreenText else extras.onSaffronSoft
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 4-Step Live Delivery Tracker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { idx, label ->
                    val completed = idx <= order.statusStep
                    val isCurrentActive = idx == order.statusStep && order.statusStep < 3
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .then(if (isCurrentActive) Modifier.gentlePulseScale(0.92f, 1.18f) else Modifier)
                                .clip(CircleShape)
                                .background(
                                    if (completed) Color(0xFF14A827)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = label,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp
                            ),
                            color = if (completed) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = extras.cardBorder)
            Spacer(Modifier.height(10.dp))

            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}× ${item.productName} (${item.variantLabel})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "₹${item.unitPrice * item.quantity}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.addressSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Paid ₹${order.grandTotal}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (order.statusStep < 3) {
                    OutlinedButton(
                        onClick = onAdvanceStatus,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next Stage", style = MaterialTheme.typography.labelMedium)
                    }
                }
                GlossyGreenPillButton(
                    text = "Reorder",
                    leadingIcon = Icons.Filled.Replay,
                    onClick = onReorder,
                    height = 40.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ServiceBookingCard(
    booking: ServiceBookingEntity,
    onCancel: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val isCancelled = booking.status == "Cancelled"

    Holographic4DCard(shape = RoundedCornerShape(22.dp), elevation = 8.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Sticker3DImage(
                        resId = R.drawable.stk_schedule_calendar,
                        contentDescription = booking.serviceTitle,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(booking.serviceTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                        Text(booking.bookingCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    color = if (isCancelled) MaterialTheme.colorScheme.errorContainer else extras.savingsGreenBg,
                    shape = CircleShape
                ) {
                    Text(
                        text = booking.status,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isCancelled) MaterialTheme.colorScheme.onErrorContainer else extras.savingsGreenText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(booking.packageTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "${booking.scheduledDate} · ${booking.timeSlot}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(booking.addressSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (booking.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Note: ${booking.notes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pay at doorstep: ₹${booking.price}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary
                )
                if (!isCancelled) {
                    OutlinedButton(onClick = onCancel, shape = CircleShape) {
                        Text("Cancel", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
