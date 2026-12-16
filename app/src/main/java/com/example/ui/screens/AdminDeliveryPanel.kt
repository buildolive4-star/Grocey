package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.OrderDoc
import com.example.ui.components.ThreeDCard
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminIndigo
import com.example.ui.theme.LocalQuickKartExtras

private data class QuickRiderPreset(
    val name: String,
    val phone: String,
    val zone: String
)

private val defaultRiders = listOf(
    QuickRiderPreset("Ravi Kumar", "9876543210", "Express Bike 1"),
    QuickRiderPreset("Amit Verma", "9811223344", "Express Bike 2"),
    QuickRiderPreset("Sandeep Singh", "9899112233", "EV Cargo Van")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDeliveryPanel(
    orders: List<OrderDoc>,
    onAssignPartner: (OrderDoc, String, String, Boolean) -> Unit,
    onUpdateOrderStatus: (OrderDoc, Long, String) -> Unit,
    onMarkCodDelivered: (OrderDoc) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterIndex by remember { mutableIntStateOf(0) }
    var assigningOrder by remember { mutableStateOf<OrderDoc?>(null) }

    val nonCancelled = remember(orders) { orders.filter { it.statusStep >= 0L } }
    val activeDispatches = remember(nonCancelled) { nonCancelled.filter { it.statusStep in 0L..2L } }
    val unassignedCount = remember(activeDispatches) { activeDispatches.count { it.deliveryPartnerName.isNullOrBlank() } }
    val outForDeliveryCount = remember(activeDispatches) { activeDispatches.count { it.statusStep == 2L } }
    val deliveredOrders = remember(nonCancelled) { nonCancelled.filter { it.statusStep == 3L } }
    val pendingCodCash = remember(activeDispatches) { activeDispatches.sumOf { it.grandTotal } }
    val collectedCodCash = remember(nonCancelled) {
        nonCancelled.filter { it.codCollected || it.statusStep == 3L }.sumOf { it.grandTotal }
    }

    val filteredOrders = remember(nonCancelled, filterIndex) {
        when (filterIndex) {
            0 -> nonCancelled.filter { it.statusStep in 0L..2L }
            1 -> nonCancelled.filter { it.statusStep in 0L..2L && it.deliveryPartnerName.isNullOrBlank() }
            2 -> nonCancelled.filter { it.statusStep == 2L }
            else -> nonCancelled.filter { it.statusStep == 3L }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Delivery Command & COD Ledger Banner
        item(key = "delivery_kpi_banner") {
            ThreeDCard(
                shape = RoundedCornerShape(22.dp),
                surfaceColor = AdminIndigo,
                ledgeColor = Color(0xFF090F20),
                borderColor = Color(0xFF3B82F6).copy(alpha = 0.4f),
                depthDp = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(AdminIndigo, Color(0xFF1E3A8A))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Delivery & Dispatch Command",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Assign riders, verify OTPs & track Cash on Delivery",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DeliveryKpiTile(
                            label = "Pending COD",
                            value = "₹$pendingCodCash",
                            accent = Color(0xFFFBBF24),
                            modifier = Modifier.weight(1f)
                        )
                        DeliveryKpiTile(
                            label = "Collected COD",
                            value = "₹$collectedCodCash",
                            accent = Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatusPill("Active: ${activeDispatches.size}", Color(0xFF93C5FD), Modifier.weight(1f))
                        MiniStatusPill("On Way: $outForDeliveryCount", Color(0xFFFDE68A), Modifier.weight(1f))
                        MiniStatusPill("Delivered: ${deliveredOrders.size}", Color(0xFF6EE7B7), Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Dispatch Filter Chips
        item(key = "delivery_filters") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterIndex == 0,
                    onClick = { filterIndex = 0 },
                    label = { Text("Active (${activeDispatches.size})") }
                )
                FilterChip(
                    selected = filterIndex == 1,
                    onClick = { filterIndex = 1 },
                    label = { Text("Needs Rider ($unassignedCount)") }
                )
                FilterChip(
                    selected = filterIndex == 2,
                    onClick = { filterIndex = 2 },
                    label = { Text("Out for Delivery ($outForDeliveryCount)") }
                )
                FilterChip(
                    selected = filterIndex == 3,
                    onClick = { filterIndex = 3 },
                    label = { Text("Delivered (${deliveredOrders.size})") }
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            item(key = "delivery_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeliveryDining,
                            contentDescription = null,
                            tint = AdminBlue,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No orders in this delivery queue",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "New Cash on Delivery customer orders appear here live for instant rider dispatch.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                AdminDeliveryDispatchCard(
                    order = order,
                    onAssignClick = { assigningOrder = order },
                    onDispatchOut = { onUpdateOrderStatus(order, 2L, "On the Way") },
                    onCollectCodDeliver = { onMarkCodDelivered(order) }
                )
            }
        }
    }

    assigningOrder?.let { target ->
        AssignDeliveryPartnerSheet(
            order = target,
            onDismiss = { assigningOrder = null },
            onConfirm = { name, phone, dispatchNow ->
                onAssignPartner(target, name, phone, dispatchNow)
                assigningOrder = null
            }
        )
    }
}

@Composable
private fun DeliveryKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = accent
            )
        }
    }
}

@Composable
private fun MiniStatusPill(text: String, textColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminDeliveryDispatchCard(
    order: OrderDoc,
    onAssignClick: () -> Unit,
    onDispatchOut: () -> Unit,
    onCollectCodDeliver: () -> Unit
) {
    val context = LocalContext.current
    val extras = LocalQuickKartExtras.current
    val isDelivered = order.statusStep == 3L
    val hasRider = !order.deliveryPartnerName.isNullOrBlank()

    ThreeDCard(
        shape = RoundedCornerShape(18.dp),
        depthDp = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("delivery_card_${order.orderCode}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row: Order Code + OTP + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.orderCode} · ₹${order.grandTotal} COD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${order.itemsCount} items · ${order.deliverySlot}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (isDelivered) extras.savingsGreenBg else extras.saffronSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDelivered) extras.savingsGreenText else extras.onSaffronSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Customer Details Box (Name, Phone, Full Address, Landmark, Pincode, Important Instructions)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.customerName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = order.customerPhone?.takeIf { it.isNotBlank() }?.let { "+91 $it" }
                                    ?: order.customerEmail,
                                style = MaterialTheme.typography.labelMedium,
                                color = AdminBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!order.customerPhone.isNullOrBlank()) {
                                Surface(
                                    onClick = {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.customerPhone}"))
                                        )
                                    },
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Call,
                                            contentDescription = "Call Customer",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Call",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = {
                                    val query = buildString {
                                        append(order.addressText)
                                        if (!order.landmark.isNullOrBlank()) append(", ${order.landmark}")
                                        if (!order.pincode.isNullOrBlank()) append(", ${order.pincode}")
                                    }
                                    val mapIntent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("geo:0,0?q=${Uri.encode(query)}")
                                    )
                                    runCatching { context.startActivity(mapIntent) }
                                },
                                color = AdminIndigo,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Map,
                                        contentDescription = "Open Address on Map",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Map",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = buildString {
                                append(order.addressText)
                                if (!order.landmark.isNullOrBlank()) append(" · Near ${order.landmark}")
                                if (!order.pincode.isNullOrBlank()) append(" · PIN ${order.pincode}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (!order.deliveryNotes.isNullOrBlank()) {
                        Surface(
                            color = extras.saffronSoft,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Notes,
                                    contentDescription = null,
                                    tint = extras.onSaffronSoft,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Note: ${order.deliveryNotes}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extras.onSaffronSoft
                                )
                            }
                        }
                    }
                }
            }

            // Items + Delivery OTP Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.itemsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!order.deliveryOtp.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = AdminIndigo,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Password,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "OTP ${order.deliveryOtp}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Assigned Rider Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.DeliveryDining,
                        contentDescription = null,
                        tint = if (hasRider) MaterialTheme.colorScheme.primary else extras.saffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (hasRider) "Rider: ${order.deliveryPartnerName}" else "No Delivery Rider Assigned",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (!order.deliveryPartnerPhone.isNullOrBlank()) {
                            Text(
                                text = "+91 ${order.deliveryPartnerPhone}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (!isDelivered) {
                    OutlinedButton(
                        onClick = onAssignClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (hasRider) "Change Rider" else "Assign Rider",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Live Action Buttons for Delivery Flow
            if (!isDelivered) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (order.statusStep < 2L) {
                        OutlinedButton(
                            onClick = onDispatchOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Out for Delivery", fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = onCollectCodDeliver,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Collect ₹${order.grandTotal} & Deliver",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Surface(
                    color = extras.savingsGreenBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = extras.savingsGreenText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Delivered · ₹${order.grandTotal} Cash on Delivery Collected",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = extras.savingsGreenText
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignDeliveryPartnerSheet(
    order: OrderDoc,
    onDismiss: () -> Unit,
    onConfirm: (partnerName: String, partnerPhone: String, markOutForDelivery: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var riderName by remember { mutableStateOf(order.deliveryPartnerName.orEmpty()) }
    var riderPhone by remember { mutableStateOf(order.deliveryPartnerPhone.orEmpty()) }
    var dispatchNow by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Assign Delivery Partner (${order.orderCode})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Quick Select Fleet Rider",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                defaultRiders.forEach { preset ->
                    val selected = riderName == preset.name && riderPhone == preset.phone
                    Surface(
                        onClick = {
                            riderName = preset.name
                            riderPhone = preset.phone
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(preset.name, fontWeight = FontWeight.Bold)
                                Text(
                                    "+91 ${preset.phone} · ${preset.zone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = riderName,
                onValueChange = { riderName = it.take(60) },
                label = { Text("Delivery Partner Name *") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = riderPhone,
                onValueChange = { riderPhone = it.filter { c -> c.isDigit() }.take(10) },
                label = { Text("Rider 10-Digit Mobile Number *") },
                prefix = { Text("+91 ") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = dispatchNow, onCheckedChange = { dispatchNow = it })
                Text(
                    text = "Mark order as 'On the Way' immediately",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = { onConfirm(riderName, riderPhone, dispatchNow) },
                enabled = riderName.trim().length >= 2 && riderPhone.filter { it.isDigit() }.length == 10,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Confirm Rider Assignment", fontWeight = FontWeight.ExtraBold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
