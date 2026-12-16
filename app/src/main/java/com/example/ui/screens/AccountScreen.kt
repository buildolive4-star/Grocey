package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.OrderEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.Clay3DIconMedallion
import com.example.ui.components.FreshCartEmeraldBackdrop
import com.example.ui.components.GlossyGreenPillButton
import com.example.ui.components.Holographic4DCard
import com.example.ui.components.Sticker3DImage
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun AccountScreen(
    profile: UserProfileEntity,
    orders: List<OrderEntity>,
    wishlistCount: Int,
    addressCount: Int,
    onUpdateProfile: (String, String, String) -> Unit,
    onSetDarkMode: (Int) -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenWishlist: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val clipboard = LocalClipboardManager.current
    var showEditDialog by remember { mutableStateOf(false) }

    val totalSaved = remember(orders) {
        orders.sumOf { it.mrpSavings + it.couponDiscount }
    }
    val initials = remember(profile.fullName) {
        profile.fullName.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "AS" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Page 7 Exact Glossy Green Profile Header with Avatar + Camera Badge + Basket Sticker + Edit Profile Pill
        item(key = "page7_profile_header") {
            FreshCartEmeraldBackdrop(bottomCornerRadius = 30.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    // Decorative 3D Basket Sticker on top-right matching Page 7
                    Sticker3DImage(
                        resId = R.drawable.stk_fresh_basket,
                        contentDescription = null,
                        floating = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                            .size(92.dp)
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Glowing Avatar Circle with green camera badge (Page 7!)
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clickable { showEditDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .shadow(10.dp, CircleShape, spotColor = Color(0xFF8CFF52))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFFFFE57F), Color(0xFF1BB82E), Color(0xFF065E13))
                                            )
                                        )
                                        .border(2.6.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1ED634))
                                        .border(1.6.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Edit avatar",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.fullName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "VIP member",
                                        tint = Color(0xFFFFEA38),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Phone,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = profile.phone,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.94f)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Email,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = profile.email,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            GlossyGreenPillButton(
                                text = "Edit Profile",
                                leadingIcon = Icons.Filled.Edit,
                                onClick = { showEditDialog = true },
                                height = 36.dp,
                                horizontalPadding = 16.dp,
                                fontSizeSp = 12.5f,
                                testTagName = "edit_profile_btn"
                            )
                        }
                    }
                }
            }
        }

        // 2. Page 7 Exact 3 Glossy Stat Cards decorated with 3D Stickers
        item(key = "page7_stats_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Page7StatCard(
                    value = "₹$totalSaved",
                    label = "Total Saved",
                    icon = Icons.Filled.AccountBalanceWallet,
                    stickerRes = R.drawable.stk_wallet_rewards,
                    modifier = Modifier.weight(1f)
                )
                Page7StatCard(
                    value = "${orders.size}",
                    label = "Orders",
                    icon = Icons.Filled.LocalOffer,
                    stickerRes = R.drawable.stk_shopping_cart,
                    modifier = Modifier.weight(1f)
                )
                Page7StatCard(
                    value = "$wishlistCount",
                    label = "Wishlist",
                    icon = Icons.Filled.Favorite,
                    stickerRes = R.drawable.stk_five_star,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Page 7 Exact "App Appearance" Card with Glowing Green Active Pill
        item(key = "page7_appearance_card") {
            Holographic4DCard(
                shape = RoundedCornerShape(22.dp),
                elevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Clay3DIconMedallion(
                                icon = Icons.Filled.DarkMode,
                                contentDescription = null,
                                tint = Color.White,
                                topColor = Color(0xFF42E64C),
                                bottomColor = Color(0xFF0A7D18),
                                size = 38.dp,
                                iconSize = 20.dp,
                                isSelected = true
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "App Appearance",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                                Text(
                                    text = "Choose your preferred theme",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Sticker3DImage(
                            resId = R.drawable.stk_top_rated,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            Triple(0, "System", Icons.Filled.WbSunny),
                            Triple(1, "Light", Icons.Filled.LightMode),
                            Triple(2, "Dark", Icons.Filled.DarkMode)
                        )
                        options.forEach { (prefIdx, label, icon) ->
                            val selected = profile.darkModePreference == prefIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .then(
                                        if (selected) {
                                            Modifier
                                                .shadow(8.dp, CircleShape, spotColor = Color(0xFF1ED634))
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFF42E64C), Color(0xFF0EA320), Color(0xFF066312))
                                                    )
                                                )
                                                .border(1.3.dp, Color(0xFFA8FF80), CircleShape)
                                        } else {
                                            Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                                .border(1.dp, extras.cardBorder, CircleShape)
                                        }
                                    )
                                    .clickable { onSetDarkMode(prefIdx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) Color(0xFFFFEA38) else Color(0xFFFFA000),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold
                                        ),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Page 7 Exact 4 Floating Glossy Menu Cards with Left 3D Icon + Right 3D Sticker!
        item(key = "page7_menu_cards") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Page7StickerMenuCard(
                    icon = Icons.Filled.LocationOn,
                    iconTopColor = Color(0xFF3FE349),
                    iconBottomColor = Color(0xFF098219),
                    title = "Saved Delivery Addresses",
                    subtitle = "$addressCount saved location(s)",
                    stickerRes = R.drawable.stk_home_map_pin,
                    onClick = onOpenAddresses
                )
                Page7StickerMenuCard(
                    icon = Icons.Filled.Favorite,
                    iconTopColor = Color(0xFFFF5E6C),
                    iconBottomColor = Color(0xFFD50026),
                    title = "My Saved Wishlist",
                    subtitle = "$wishlistCount favorite product(s)",
                    stickerRes = R.drawable.stk_reward_gift,
                    onClick = onOpenWishlist
                )
                Page7StickerMenuCard(
                    icon = Icons.Filled.LocalOffer,
                    iconTopColor = Color(0xFFFFCA28),
                    iconBottomColor = Color(0xFFE65100),
                    title = "Apply Grand Opening Offer (FIRST50)",
                    subtitle = "Flat ₹50 OFF on orders above ₹499",
                    stickerRes = R.drawable.stk_gift_discount,
                    onClick = { onApplyCoupon("FIRST50") }
                )
                Page7StickerMenuCard(
                    icon = Icons.Filled.SupportAgent,
                    iconTopColor = Color(0xFF45E856),
                    iconBottomColor = Color(0xFF0C8A22),
                    title = "WhatsApp Express Support",
                    subtitle = "Tap to copy +91 9762694570 · 9 AM – 9 PM",
                    stickerRes = R.drawable.stk_support_agent,
                    trailingIcon = Icons.Filled.ContentCopy,
                    onClick = {
                        clipboard.setText(AnnotatedString("+91 9762694570"))
                        onShowMessage("Support number +91 9762694570 copied!")
                    }
                )
            }
        }

        // Brand Footer with FreshCart Logo Sticker
        item(key = "brand_footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sticker3DImage(
                    resId = R.drawable.stk_freshcart_logo,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "FreshCart · QuickKart 24",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Freshness at Your Doorstep · 15-Min Express",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.fullName) }
        var phone by remember { mutableStateOf(profile.phone) }
        var email by remember { mutableStateOf(profile.email) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(name, phone, email)
                    showEditDialog = false
                }) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun Page7StatCard(
    value: String,
    label: String,
    icon: ImageVector,
    @DrawableRes stickerRes: Int,
    modifier: Modifier = Modifier
) {
    Holographic4DCard(
        shape = RoundedCornerShape(20.dp),
        elevation = 8.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Sticker3DImage(
                resId = stickerRes,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp)
            )
            Column {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF14A827),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun Page7StickerMenuCard(
    icon: ImageVector,
    iconTopColor: Color,
    iconBottomColor: Color,
    title: String,
    subtitle: String,
    @DrawableRes stickerRes: Int,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    onClick: () -> Unit
) {
    Holographic4DCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = 7.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Clay3DIconMedallion(
                icon = icon,
                contentDescription = null,
                tint = Color.White,
                topColor = iconTopColor,
                bottomColor = iconBottomColor,
                size = 42.dp,
                iconSize = 21.dp,
                isSelected = true
            )
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Sticker3DImage(
                resId = stickerRes,
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
