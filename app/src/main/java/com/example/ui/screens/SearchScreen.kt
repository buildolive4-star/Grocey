package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItemDetail
import com.example.data.model.GroceryProduct
import com.example.data.model.HomeService
import com.example.ui.SortOption
import com.example.ui.components.ProductCard
import com.example.ui.theme.LocalQuickKartExtras

@Composable
fun SearchScreen(
    query: String,
    sortOption: SortOption,
    filterTag: String,
    products: List<GroceryProduct>,
    services: List<HomeService>,
    selectedVariants: Map<String, Int>,
    cartItems: List<CartItemDetail>,
    wishlistIds: Set<String>,
    userRatings: Map<String, Int>,
    onQueryChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onFilterChange: (String) -> Unit,
    onSelectVariant: (String, Int) -> Unit,
    onUpdateCart: (String, String, Int) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onBookService: (HomeService) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalQuickKartExtras.current
    val trendingTags = remember {
        listOf("Onion", "Curry Leaves", "Dahi", "Biryani", "Pizza", "Apple", "Paneer", "Barber", "Mobile Repair")
    }

    val matchingServices = remember(query, services) {
        if (query.isBlank()) emptyList()
        else services.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }
    }

    val filteredProducts = remember(query, sortOption, filterTag, products) {
        val searched = if (query.isBlank()) products else products.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true) ||
                it.category.title.contains(query, ignoreCase = true)
        }
        val tagged = when (filterTag) {
            "Under ₹50" -> searched.filter { it.variants.first().price <= 50 }
            "Under ₹100" -> searched.filter { it.variants.first().price <= 100 }
            "Organic" -> searched.filter { it.isOrganic }
            "4.8★+" -> searched.filter { it.rating >= 4.8f }
            else -> searched
        }
        when (sortOption) {
            SortOption.RELEVANCE -> tagged
            SortOption.PRICE_LOW -> tagged.sortedBy { it.variants.first().price }
            SortOption.PRICE_HIGH -> tagged.sortedByDescending { it.variants.first().price }
            SortOption.DISCOUNT -> tagged.sortedByDescending { it.variants.first().discountPercent }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Input Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("search_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input_field"),
                        placeholder = { Text("Search groceries, food, or home services…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = extras.cardBorder
                        )
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(listOf("All", "Under ₹50", "Under ₹100", "Organic", "4.8★+")) { tag ->
                        FilterChip(
                            selected = filterTag == tag,
                            onClick = { onFilterChange(tag) },
                            label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                // Sort Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(SortOption.entries) { opt ->
                        FilterChip(
                            selected = sortOption == opt,
                            onClick = { onSortChange(opt) },
                            label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (query.isBlank()) {
                item(key = "trending") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Trending Searches",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(trendingTags) { term ->
                            Surface(
                                onClick = { onQueryChange(term) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.cardBorder)
                            ) {
                                Text(
                                    text = term,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (matchingServices.isNotEmpty()) {
                item(key = "matched_services_header") {
                    Text(
                        text = "Matching Doorstep Services",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(matchingServices, key = { "svc_res_${it.id}" }) { svc ->
                    Surface(
                        onClick = { onBookService(svc) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = serviceIcon(svc.id),
                                        contentDescription = svc.title,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(svc.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(svc.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "From ₹${svc.startingPrice}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item(key = "results_count") {
                Text(
                    text = "${filteredProducts.size} Products Found",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val rows = filteredProducts.chunked(2)
            items(rows.size, key = { "search_row_$it" }) { idx ->
                val pair = rows[idx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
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
                            onCardClick = { onProductClick(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
