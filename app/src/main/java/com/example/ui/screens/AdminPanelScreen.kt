package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CouponDoc
import com.example.data.firebase.OrderDoc
import com.example.data.firebase.ProductDoc
import com.example.data.firebase.ServiceBookingDoc
import com.example.ui.AdminMetrics
import com.example.ui.AdminTab
import com.example.ui.components.ProductMediaThumbnail
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminIndigo
import com.example.ui.theme.LocalQuickKartExtras

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState

@Composable
fun AdminPanelScreen(
    adminEmail: String,
    activeTab: AdminTab,
    metrics: AdminMetrics,
    products: List<ProductDoc>,
    orders: List<OrderDoc>,
    serviceBookings: List<ServiceBookingDoc>,
    coupons: List<CouponDoc>,
    isBusy: Boolean,
    canSwitchToUserMode: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (AdminTab) -> Unit,
    onSwitchToUserMode: () -> Unit,
    onSignOut: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (ProductDoc, Boolean, () -> Unit) -> Unit,
    onToggleProductActive: (ProductDoc) -> Unit,
    onAdjustStock: (ProductDoc, Long) -> Unit,
    onDeleteProduct: (ProductDoc) -> Unit,
    onUpdateOrderStatus: (OrderDoc, Long, String) -> Unit,
    onAssignDeliveryPartner: (OrderDoc, String, String, Boolean) -> Unit,
    onMarkCodDelivered: (OrderDoc) -> Unit,
    onUpdateServiceStatus: (ServiceBookingDoc, String) -> Unit,
    onSaveCoupon: (CouponDoc, () -> Unit) -> Unit,
    onToggleCoupon: (CouponDoc) -> Unit,
    onDeleteCoupon: (CouponDoc) -> Unit
) {
    BackHandler(enabled = canSwitchToUserMode, onBack = onSwitchToUserMode)

    var showProductSheet by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductDoc?>(null) }
    var showCouponSheet by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = AdminIndigo) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "KPM Fresh Mart Admin",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = adminEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = if (canSwitchToUserMode) onSwitchToUserMode else onSignOut,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.testTag(
                            if (canSwitchToUserMode) "admin_switch_to_store_btn" else "admin_sign_out_btn"
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (canSwitchToUserMode) Icons.Filled.Storefront else Icons.AutoMirrored.Filled.Logout,
                                contentDescription = if (canSwitchToUserMode) "Switch to User Panel" else "Sign Out",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (canSwitchToUserMode) "User App" else "Sign Out",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = activeTab == AdminTab.DASHBOARD,
                    onClick = { onSelectTab(AdminTab.DASHBOARD) },
                    icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Overview") }
                )
                NavigationBarItem(
                    selected = activeTab == AdminTab.ORDERS,
                    onClick = { onSelectTab(AdminTab.ORDERS) },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = activeTab == AdminTab.DELIVERY,
                    onClick = { onSelectTab(AdminTab.DELIVERY) },
                    icon = { Icon(Icons.Filled.LocalShipping, contentDescription = "Delivery Panel") },
                    label = { Text("Delivery") }
                )
                NavigationBarItem(
                    selected = activeTab == AdminTab.CATALOG,
                    onClick = { onSelectTab(AdminTab.CATALOG) },
                    icon = { Icon(Icons.Filled.Inventory2, contentDescription = "Catalog") },
                    label = { Text("Catalog") }
                )
                NavigationBarItem(
                    selected = activeTab == AdminTab.SERVICES,
                    onClick = { onSelectTab(AdminTab.SERVICES) },
                    icon = { Icon(Icons.Filled.Build, contentDescription = "Services & Coupons") },
                    label = { Text("More") }
                )
            }
        },
        floatingActionButton = {
            when (activeTab) {
                AdminTab.CATALOG -> FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductSheet = true
                    },
                    containerColor = AdminBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Product")
                }
                AdminTab.SERVICES -> FloatingActionButton(
                    onClick = { showCouponSheet = true },
                    containerColor = AdminBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_coupon_fab")
                ) {
                    Icon(Icons.Filled.LocalOffer, contentDescription = "Add Coupon")
                }
                else -> Unit
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                AdminTab.DASHBOARD -> AdminDashboardOverview(
                    metrics = metrics,
                    recentOrders = orders.take(5),
                    isBusy = isBusy,
                    onSeedCatalog = onSeedCatalog,
                    onOpenOrders = { onSelectTab(AdminTab.ORDERS) },
                    onOpenAddProduct = {
                        editingProduct = null
                        showProductSheet = true
                    },
                    onUpdateOrderStatus = onUpdateOrderStatus
                )
                AdminTab.ORDERS -> AdminOrdersManager(
                    orders = orders,
                    onUpdateOrderStatus = onUpdateOrderStatus
                )
                AdminTab.DELIVERY -> AdminDeliveryPanel(
                    orders = orders,
                    onAssignPartner = onAssignDeliveryPartner,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onMarkCodDelivered = onMarkCodDelivered
                )
                AdminTab.CATALOG -> AdminCatalogManager(
                    products = products,
                    onEditProduct = { prod ->
                        editingProduct = prod
                        showProductSheet = true
                    },
                    onToggleActive = onToggleProductActive,
                    onAdjustStock = onAdjustStock,
                    onDeleteProduct = onDeleteProduct
                )
                AdminTab.SERVICES -> AdminServicesAndCouponsManager(
                    bookings = serviceBookings,
                    coupons = coupons,
                    onUpdateBookingStatus = onUpdateServiceStatus,
                    onToggleCoupon = onToggleCoupon,
                    onDeleteCoupon = onDeleteCoupon
                )
            }
        }
    }

    if (showProductSheet) {
        AdminProductEditorSheet(
            existing = editingProduct,
            isBusy = isBusy,
            onSave = { doc, isNew ->
                onSaveProduct(doc, isNew) { showProductSheet = false }
            },
            onDismiss = { showProductSheet = false }
        )
    }

    if (showCouponSheet) {
        AdminCouponCreatorSheet(
            isBusy = isBusy,
            onSave = { doc ->
                onSaveCoupon(doc) { showCouponSheet = false }
            },
            onDismiss = { showCouponSheet = false }
        )
    }
}

@Composable
private fun AdminDashboardOverview(
    metrics: AdminMetrics,
    recentOrders: List<OrderDoc>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onUpdateOrderStatus: (OrderDoc, Long, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "kpi_row_1") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard(
                    title = "Live Revenue",
                    value = "₹${metrics.totalRevenue}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Pending Orders",
                    value = "${metrics.pendingOrders}",
                    accent = Color(0xFFEA580C),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "kpi_row_2") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard(
                    title = "Live Products",
                    value = "${metrics.totalProducts}",
                    accent = AdminBlue,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Low Stock (≤10)",
                    value = "${metrics.lowStockProducts}",
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "quick_actions") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Firebase Store Sync",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onSeedCatalog,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_seed_store_btn")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isBusy) "Syncing…" else "Seed 26 Products & 3 Coupons to Firebase",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenAddProduct,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Item")
                        }
                        OutlinedButton(
                            onClick = onOpenOrders,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("All Orders (${metrics.totalOrders})")
                        }
                    }
                }
            }
        }

        item(key = "recent_orders_title") {
            Text(
                text = "Recent Live Orders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (recentOrders.isEmpty()) {
            item(key = "no_orders_yet") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No customer orders yet. Orders placed in the User App appear here instantly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentOrders, key = { it.id }) { order ->
                AdminOrderCard(order = order, onUpdateStatus = onUpdateOrderStatus)
            }
        }
    }
}

@Composable
private fun AdminOrdersManager(
    orders: List<OrderDoc>,
    onUpdateOrderStatus: (OrderDoc, Long, String) -> Unit
) {
    var filterIdx by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Active", "Delivered", "Cancelled")
    val filtered = remember(orders, filterIdx) {
        when (filterIdx) {
            1 -> orders.filter { it.statusStep in 0L..2L }
            2 -> orders.filter { it.statusStep == 3L }
            3 -> orders.filter { it.statusStep < 0L }
            else -> orders
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters.indices.toList()) { idx ->
                FilterChip(
                    selected = filterIdx == idx,
                    onClick = { filterIdx = idx },
                    label = { Text(filters[idx]) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No orders in '${filters[filterIdx]}'",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { order ->
                    AdminOrderCard(order = order, onUpdateStatus = onUpdateOrderStatus)
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderDoc,
    onUpdateStatus: (OrderDoc, Long, String) -> Unit
) {
    val extras = LocalQuickKartExtras.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${order.orderCode} · ₹${order.grandTotal}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${order.customerName} (${order.paymentMethod})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (order.statusStep == 3L) extras.savingsGreenBg else extras.saffronSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (order.statusStep == 3L) extras.savingsGreenText else extras.onSaffronSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = order.itemsSummary, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Address: ${order.addressText}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val actions = listOf(
                    Triple(0L, "Confirmed", "Confirm"),
                    Triple(1L, "Packing", "Pack"),
                    Triple(2L, "On the Way", "Dispatch"),
                    Triple(3L, "Delivered", "Deliver"),
                    Triple(-1L, "Cancelled", "Cancel")
                )
                items(actions) { (step, statusLabel, btnText) ->
                    val isCurrent = order.statusStep == step
                    FilterChip(
                        selected = isCurrent,
                        onClick = { if (!isCurrent) onUpdateStatus(order, step, statusLabel) },
                        label = { Text(btnText, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminCatalogManager(
    products: List<ProductDoc>,
    onEditProduct: (ProductDoc) -> Unit,
    onToggleActive: (ProductDoc) -> Unit,
    onAdjustStock: (ProductDoc, Long) -> Unit,
    onDeleteProduct: (ProductDoc) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(products, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) products
        else products.filter {
            it.name.lowercase().contains(q) || it.categoryEnum.title.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Filter ${products.size} live products…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { prod ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProductMediaThumbnail(
                                imageUrl = prod.imageUrl,
                                artKey = prod.artKeyEnum,
                                contentDescription = prod.name,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${prod.unitLabel} · ₹${prod.priceInt} (MRP ₹${prod.mrpInt})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Stock: ${prod.stockInt} · ${prod.categoryEnum.shortTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prod.stockInt <= 10) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prod.active,
                                onCheckedChange = { onToggleActive(prod) }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onAdjustStock(prod, -5L) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("5", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { onAdjustStock(prod, 10L) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("10", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditProduct(prod) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit product", tint = AdminBlue)
                                }
                                IconButton(onClick = { onDeleteProduct(prod) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminServicesAndCouponsManager(
    bookings: List<ServiceBookingDoc>,
    coupons: List<CouponDoc>,
    onUpdateBookingStatus: (ServiceBookingDoc, String) -> Unit,
    onToggleCoupon: (CouponDoc) -> Unit,
    onDeleteCoupon: (CouponDoc) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "coupons_hdr") {
            Text(
                text = "Promo Coupons (${coupons.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
        items(coupons, key = { "cp_${it.id}" }) { cp ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${cp.code} · ${cp.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${cp.description} · Min ₹${cp.minOrder}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = cp.active, onCheckedChange = { onToggleCoupon(cp) })
                    IconButton(onClick = { onDeleteCoupon(cp) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete coupon", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item(key = "bookings_hdr") {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Doorstep Service Bookings (${bookings.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (bookings.isEmpty()) {
            item(key = "no_bookings") {
                Text(
                    text = "No service bookings yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(bookings, key = { "bk_${it.id}" }) { bk ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${bk.serviceTitle} · ${bk.bookingCode} (₹${bk.price})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${bk.customerName} · ${bk.packageTitle}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Slot: ${bk.scheduledSlot} · ${bk.addressText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Confirmed", "In Progress", "Completed", "Cancelled")) { st ->
                                FilterChip(
                                    selected = bk.status == st,
                                    onClick = { if (bk.status != st) onUpdateBookingStatus(bk, st) },
                                    label = { Text(st, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}
