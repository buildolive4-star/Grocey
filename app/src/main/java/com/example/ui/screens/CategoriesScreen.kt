package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.ProductCategory
import com.example.ui.components.ProductCard
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun CategoriesScreen(
    products: List<GroceryProduct>,
    selectedCategory: ProductCategory,
    selectedVariants: Map<String, Int>,
    cartItems: List<CartItemDetail>,
    wishlistIds: Set<String>,
    userRatings: Map<String, Int>,
    onSelectCategory: (ProductCategory) -> Unit,
    onSelectVariant: (String, Int) -> Unit,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onOpenSearch: () -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val browseCategories = remember { ProductCategory.entries.filter { it != ProductCategory.ALL } }
    var subFilter by remember(selectedCategory) { mutableStateOf("All") }

    val filtered = remember(products, selectedCategory, subFilter) {
        val base = products.filter { it.category == selectedCategory }
        when (subFilter) {
            "Organic" -> base.filter { it.isOrganic }
            "Under ₹100" -> base.filter { it.variants.first().price < 100 }
            "Best Sellers" -> base.filter { it.isPopular }
            else -> base
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = selectedCategory.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${filtered.size} fresh items · Delivery in ${selectedCategory.etaLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("categories_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search products",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Row(modifier = Modifier.weight(1f)) {
            // Left Vertical Blinkit-Style Category Rail
            LazyColumn(
                modifier = Modifier
                    .width(86.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface),
                contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp)
            ) {
                items(browseCategories, key = { it.name }) { cat ->
                    val active = cat == selectedCategory
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCategory(cat) }
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(vertical = 12.dp)
                            .testTag("rail_cat_${cat.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = cat.title,
                                    tint = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = cat.shortTitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                                ),
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            VerticalDivider(color = extras.cardBorder)

            // Right Product Pane
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "sub_filters") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("All", "Best Sellers", "Organic", "Under ₹100")) { tag ->
                            FilterChip(
                                selected = subFilter == tag,
                                onClick = { subFilter = tag },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No items match '$subFilter' in this aisle.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filtered, key = { "cat_item_${it.id}" }) { product ->
                        val vIdx = selectedVariants[product.id] ?: 0
                        val variant = product.variants[vIdx.coerceIn(0, product.variants.lastIndex)]
                        val qty = cartItems.firstOrNull {
                            it.product.id == product.id && it.variant.label == variant.label
                        }?.quantity ?: 0
                        ProductCard(
                            product = product,
                            selectedVariantIndex = vIdx,
                            cartQuantity = qty,
                            isWishlisted = wishlistIds.contains(product.id),
                            userRating = userRatings[product.id],
                            onSelectVariant = { onSelectVariant(product.id, it) },
                            onAddOrIncrement = { onUpdateCart(product.id, variant.label, 1) },
                            onDecrement = { onUpdateCart(product.id, variant.label, -1) },
                            onToggleWishlist = { onToggleWishlist(product.id) },
                            onCardClick = { onProductClick(product) }
                        )
                    }
                }
            }
        }
    }
}
