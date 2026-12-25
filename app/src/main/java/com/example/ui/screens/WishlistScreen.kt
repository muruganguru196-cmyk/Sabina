package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.model.SabinaCatalog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SabinaBackTopBar
import com.example.ui.components.SabinaProductCard

@Composable
fun WishlistScreen(
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onBrowseHome: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onMoveToBag: (Product) -> Unit
) {
    val savedProducts = remember(wishlistIds) {
        SabinaCatalog.products.filter { wishlistIds.contains(it.id) }
    }
    val rows = remember(savedProducts) { savedProducts.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SabinaBackTopBar(
            title = "Wishlist (${savedProducts.size})",
            onBack = onBack
        )

        if (savedProducts.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Outlined.FavoriteBorder,
                title = "Your wishlist is empty",
                subtitle = "Tap the heart icon on sarees, kurtis, or jewellery to save favorites for later.",
                ctaLabel = "Explore Sabina",
                onCtaClick = onBrowseHome
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            SabinaProductCard(
                                product = product,
                                isWishlisted = true,
                                onClick = { onProductClick(product) },
                                onToggleWishlist = { onToggleWishlist(product) },
                                onQuickAdd = { onMoveToBag(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
