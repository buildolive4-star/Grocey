package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.ProductDoc
import com.example.data.model.ProductCategory
import com.example.ui.components.CrispProductCard

@Composable
fun CategoriesScreen(
    products: List<ProductDoc>,
    selectedCategory: ProductCategory,
    cartQuantities: Map<String, Int>,
    wishlistIds: Set<String>,
    onSelectCategory: (ProductCategory) -> Unit,
    onProductClick: (ProductDoc) -> Unit,
    onIncrementProduct: (ProductDoc) -> Unit,
    onDecrementProduct: (ProductDoc) -> Unit,
    onToggleWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(products, selectedCategory) {
        if (selectedCategory == ProductCategory.ALL) products
        else products.filter { it.categoryEnum == selectedCategory }
    }
    val rows = remember(filtered) { filtered.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 14.dp, bottom = 10.dp)
        ) {
            Text(
                text = "Browse Store Aisles",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Text(
                text = "${filtered.size} live items · ${selectedCategory.etaLabel} delivery",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProductCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.shortTitle) },
                        modifier = Modifier.testTag("filter_chip_${category.name}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No items in ${selectedCategory.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Try switching to All Items or another aisle.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = rows,
                    key = { pair -> pair.joinToString("_") { it.id } },
                    contentType = { "category_pair" }
                ) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { prod ->
                            CrispProductCard(
                                product = prod,
                                quantityInCart = cartQuantities[prod.id] ?: 0,
                                isWishlisted = prod.id in wishlistIds,
                                onCardClick = { onProductClick(prod) },
                                onIncrement = { onIncrementProduct(prod) },
                                onDecrement = { onDecrementProduct(prod) },
                                onToggleWishlist = { onToggleWishlist(prod.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
