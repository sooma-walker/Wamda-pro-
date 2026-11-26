package com.wamdapro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wamdapro.app.data.model.ProductDto
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.components.EmptyStateCard
import com.wamdapro.app.ui.components.ProductCard
import com.wamdapro.app.ui.theme.*

@Composable
fun CategoriesScreen(
    state: WamdaUiState,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    onOpenProduct: (ProductDto) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    if (selectedCategoryId == null) {
        val gradients = listOf(
            listOf(Color(0xFF0E4D45), Color(0xFF0E172A)),
            listOf(Color(0xFF4C1D95), Color(0xFF0E172A)),
            listOf(Color(0xFF1D4ED8), Color(0xFF0E172A)),
            listOf(Color(0xFF92400E), Color(0xFF0E172A)),
            listOf(Color(0xFF0369A1), Color(0xFF0E172A)),
            listOf(Color(0xFF831843), Color(0xFF0E172A))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WamdaBg)
                .padding(16.dp)
        ) {
            Text("جميع أقسام المتجر", color = WamdaTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("تصفح الباقات والمنتجات الرقمية المتوفرة", color = WamdaTextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.categories, key = { it.id }) { cat ->
                    val count = state.products.count { it.categoryId == cat.id || it.category == cat.id }
                    val colors = gradients[kotlin.math.abs(cat.id.hashCode()) % gradients.size]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clickable { onSelectCategory(cat.id) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, WamdaBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(colors))
                                .padding(12.dp)
                        ) {
                            Surface(
                                color = WamdaBg.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "$count منتج",
                                    color = WamdaCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.align(Alignment.BottomCenter),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Category, null, tint = Color.White, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = cat.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        val category = state.categories.find { it.id == selectedCategoryId }
        var sortMode by remember { mutableStateOf("default") }
        var onlyAvailable by remember { mutableStateOf(false) }

        val products = remember(state.products, selectedCategoryId, sortMode, onlyAvailable) {
            val base = state.products.filter {
                (it.categoryId == selectedCategoryId || it.category == selectedCategoryId) &&
                    (!onlyAvailable || it.inStock)
            }
            when (sortMode) {
                "price_asc" -> base.sortedBy { it.priceUSD }
                "price_desc" -> base.sortedByDescending { it.priceUSD }
                "top_sales" -> base.sortedByDescending { it.salesCount }
                else -> base
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(WamdaBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onSelectCategory(null) }) {
                        Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                        Spacer(Modifier.width(4.dp))
                        Text("الأقسام", color = WamdaCyan)
                    }
                    Text(
                        text = category?.title ?: "القسم",
                        color = WamdaTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${products.size} منتج", color = WamdaTextSecondary, fontSize = 12.sp)
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = sortMode == "default",
                        onClick = { sortMode = "default" },
                        label = { Text("الافتراضي", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = sortMode == "price_asc",
                        onClick = { sortMode = "price_asc" },
                        label = { Text("الأقل سعراً", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = sortMode == "top_sales",
                        onClick = { sortMode = "top_sales" },
                        label = { Text("الأكثر مبيعاً", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = onlyAvailable,
                        onClick = { onlyAvailable = !onlyAvailable },
                        label = { Text("المتوفر فقط", fontSize = 11.sp) }
                    )
                }
            }

            if (products.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory,
                        title = "لا توجد منتجات مطابقة",
                        subtitle = "جرّب تغيير الفلتر أو تصفح قسم آخر."
                    )
                }
            } else {
                items(products, key = { it.id }) { prod ->
                    ProductCard(
                        product = prod,
                        currency = state.currency,
                        isFavorite = state.favorites.contains(prod.id),
                        onToggleFavorite = { onToggleFavorite(prod.id) },
                        onClick = { onOpenProduct(prod) }
                    )
                }
            }
        }
    }
}
