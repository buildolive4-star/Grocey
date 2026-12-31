package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CouponDoc
import com.example.data.firebase.ProductDoc
import com.example.data.model.ProductCategory
import com.example.data.remote.ImgBbUploader
import com.example.ui.components.ProductArtKey
import com.example.ui.components.ProductMediaThumbnail
import com.example.ui.components.ProductStudioArtwork
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductEditorSheet(
    existing: ProductDoc?,
    isBusy: Boolean,
    onSave: (ProductDoc, isNew: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isNew = existing == null

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var subtitle by remember { mutableStateOf(existing?.subtitle ?: "") }
    var unitLabel by remember { mutableStateOf(existing?.unitLabel ?: "500 g") }
    var priceStr by remember { mutableStateOf(existing?.price?.toString() ?: "49") }
    var mrpStr by remember { mutableStateOf(existing?.mrp?.toString() ?: "60") }
    var stockStr by remember { mutableStateOf(existing?.stock?.toString() ?: "50") }
    var category by remember { mutableStateOf(existing?.categoryEnum ?: ProductCategory.VEGETABLES) }
    var artKey by remember { mutableStateOf(existing?.artKeyEnum ?: ProductArtKey.ONION) }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }
    var uploadingPhoto by remember { mutableStateOf(false) }
    var uploadStatusMsg by remember { mutableStateOf<String?>(null) }
    var uploadIsError by remember { mutableStateOf(false) }

    var active by remember { mutableStateOf(existing?.active ?: true) }
    var popular by remember { mutableStateOf(existing?.popular ?: true) }
    var flashDeal by remember { mutableStateOf(existing?.flashDeal ?: false) }
    var organic by remember { mutableStateOf(existing?.organic ?: false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadingPhoto = true
            uploadStatusMsg = "Uploading photo to ImgBB…"
            uploadIsError = false
            scope.launch {
                ImgBbUploader.uploadProductImage(context, uri)
                    .onSuccess { uploadedUrl ->
                        imageUrl = uploadedUrl
                        uploadStatusMsg = "Photo uploaded live to ImgBB!"
                        uploadIsError = false
                    }
                    .onFailure { err ->
                        uploadStatusMsg = err.message ?: "Upload failed. Check internet & IMGBB_API_KEY."
                        uploadIsError = true
                    }
                uploadingPhoto = false
            }
        }
    }

    val shopCategories = remember { ProductCategory.entries.filter { it != ProductCategory.ALL } }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isNew) "Add New Live Product" else "Edit Product",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // ImgBB Product Photo Upload Section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductMediaThumbnail(
                            imageUrl = imageUrl.ifBlank { null },
                            artKey = artKey,
                            contentDescription = "Product preview",
                            modifier = Modifier.size(72.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Product Photo (ImgBB Cloud)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    enabled = !uploadingPhoto,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("admin_upload_photo_btn")
                                ) {
                                    if (uploadingPhoto) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Uploading…", style = MaterialTheme.typography.labelMedium)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.CloudUpload,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (imageUrl.isBlank()) "Upload Photo" else "Change Photo",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                                if (imageUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            imageUrl = ""
                                            uploadStatusMsg = null
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove photo",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (uploadStatusMsg != null) {
                        Text(
                            text = uploadStatusMsg ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uploadIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it.take(600) },
                        label = { Text("Image URL (auto-filled after ImgBB upload)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(120) },
                label = { Text("Product Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_prod_name_input")
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it.take(200) },
                label = { Text("Short Description / Origin") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it.take(40) },
                    label = { Text("Pack Size") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stockStr,
                    onValueChange = { stockStr = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Stock Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Sale Price (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = mrpStr,
                    onValueChange = { mrpStr = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("MRP (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Category", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shopCategories, key = { it.name }) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.shortTitle) }
                    )
                }
            }

            Text("Fallback Studio Icon", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProductArtKey.entries, key = { it.name }) { art ->
                    FilterChip(
                        selected = artKey == art,
                        onClick = { artKey = art },
                        leadingIcon = {
                            ProductStudioArtwork(
                                artKey = art,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        label = { Text(art.name.lowercase().replace('_', ' '), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            AdminSwitchRow("Visible in Store (Active)", active) { active = it }
            AdminSwitchRow("Featured in Bestsellers", popular) { popular = it }
            AdminSwitchRow("Show in Lightning Deals", flashDeal) { flashDeal = it }
            AdminSwitchRow("100% Organic Badge", organic) { organic = it }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    val price = (priceStr.toLongOrNull() ?: 1L).coerceAtLeast(1L)
                    val mrp = (mrpStr.toLongOrNull() ?: price).coerceAtLeast(price)
                    val stock = (stockStr.toLongOrNull() ?: 25L).coerceAtLeast(0L)
                    val updated = (existing ?: ProductDoc()).copy(
                        name = name.trim(),
                        subtitle = subtitle.trim(),
                        category = category.name,
                        artKey = artKey.name,
                        imageUrl = imageUrl.trim().takeIf { it.isNotEmpty() },
                        unitLabel = unitLabel.trim().ifBlank { "1 pack" },
                        price = price,
                        mrp = mrp,
                        stock = stock,
                        active = active,
                        popular = popular,
                        flashDeal = flashDeal,
                        organic = organic
                    )
                    onSave(updated, isNew)
                },
                enabled = !isBusy && !uploadingPhoto && name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_save_product_btn")
            ) {
                Text(
                    text = if (isNew) "Publish Product Live" else "Save Changes Live",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCouponCreatorSheet(
    isBusy: Boolean,
    onSave: (CouponDoc) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var minOrderStr by remember { mutableStateOf("199") }
    var flatStr by remember { mutableStateOf("40") }
    var percentStr by remember { mutableStateOf("0") }
    var maxDiscStr by remember { mutableStateOf("80") }
    var freeDeliveryOnly by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Create Live Promo Coupon",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(20) },
                label = { Text("Coupon Code (e.g. SAVE50) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                label = { Text("Offer Headline *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(200) },
                label = { Text("Terms / Description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minOrderStr,
                    onValueChange = { minOrderStr = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Min Order (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = flatStr,
                    onValueChange = { flatStr = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Flat Off (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = percentStr,
                    onValueChange = { percentStr = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Percent Off (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxDiscStr,
                    onValueChange = { maxDiscStr = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Max Off (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            AdminSwitchRow("Free Delivery Only Coupon", freeDeliveryOnly) { freeDeliveryOnly = it }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    val doc = CouponDoc(
                        code = code.trim().uppercase(),
                        title = title.trim().ifBlank { "Special Offer" },
                        description = description.trim().ifBlank { "Valid on KPM Fresh Mart orders" },
                        minOrder = (minOrderStr.toLongOrNull() ?: 0L),
                        flatDiscount = if (freeDeliveryOnly) 0L else (flatStr.toLongOrNull() ?: 0L),
                        percentDiscount = if (freeDeliveryOnly) 0L else (percentStr.toLongOrNull() ?: 0L).coerceAtMost(90L),
                        maxDiscount = (maxDiscStr.toLongOrNull() ?: 0L),
                        freeDeliveryOnly = freeDeliveryOnly,
                        active = true
                    )
                    onSave(doc)
                },
                enabled = !isBusy && code.isNotBlank() && title.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Publish Coupon Live", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
