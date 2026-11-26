package com.wamdapro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wamdapro.app.R
import com.wamdapro.app.core.network.NetworkClient
import com.wamdapro.app.data.model.ProductDto
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.components.CurrencyToggleRow
import com.wamdapro.app.ui.components.Formatters
import com.wamdapro.app.ui.components.ProductCard
import com.wamdapro.app.ui.theme.*

@Composable
fun HomeScreen(
    state: WamdaUiState,
    onRefresh: () -> Unit,
    onCurrencyChange: (String) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenExchange: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenProduct: (ProductDto) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredProducts = remember(state.products, searchQuery) {
        if (searchQuery.isBlank()) state.products
        else state.products.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.categoryName.contains(searchQuery, ignoreCase = true)
        }
    }

    val bestSellers = remember(state.products) {
        state.products.filter { it.salesCount > 0 }.sortedByDescending { it.salesCount }.take(6)
    }

    val discountedProducts = remember(state.products) {
        state.products.filter { it.discountPercent > 0 }.take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Official Brand & User Header Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { if (!state.isLoggedIn) onOpenAuth() }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.wamda_logo),
                                contentDescription = "شعار ومضة برو",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(WamdaBg)
                                    .padding(4.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (state.isLoggedIn) "أهلاً، ${state.user?.name}" else "أهلاً بك في ومضة برو",
                                    color = WamdaTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (state.isLoggedIn) {
                                        "رصيدك: ${Formatters.formatPrice(state.user?.balanceSDG ?: 0.0, state.user?.balanceUSD ?: 0.0, state.currency)}"
                                    } else {
                                        "اضغط لتسجيل الدخول / حساب جديد"
                                    },
                                    color = if (state.isLoggedIn) WamdaEmerald else WamdaCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BadgedBox(
                                badge = {
                                    if (state.unreadNotificationsCount > 0) {
                                        Badge(containerColor = WamdaError) {
                                            Text("${state.unreadNotificationsCount}", fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(WamdaSurfaceElevated)
                                ) {
                                    Icon(Icons.Default.Notifications, "الإشعارات", tint = WamdaTextPrimary)
                                }
                            }

                            BadgedBox(
                                badge = {
                                    if (state.cartCount > 0) {
                                        Badge(containerColor = WamdaPrimary) {
                                            Text("${state.cartCount}", fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                IconButton(
                                    onClick = onOpenCart,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(WamdaSurfaceElevated)
                                ) {
                                    Icon(Icons.Default.ShoppingCart, "السلة", tint = WamdaTextPrimary)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("عملة التسوق", color = WamdaTextSecondary, fontSize = 11.sp)
                            Text("حلول رقمية بلا حدود", color = WamdaTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        CurrencyToggleRow(selectedCurrency = state.currency, onSelect = onCurrencyChange)
                    }
                }
            }
        }

        // 2. Quick Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ابحث عن منتج، اشتراك، أو خدمة شحن...", color = WamdaTextSecondary, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = WamdaPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, null, tint = WamdaTextSecondary)
                        }
                    } else {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, "تحديث", tint = WamdaTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WamdaSurface,
                    unfocusedContainerColor = WamdaSurface,
                    focusedBorderColor = WamdaPrimary,
                    unfocusedBorderColor = WamdaBorder
                )
            )
        }

        // 3. Real Offers Banner Slider (when not searching)
        if (searchQuery.isBlank() && state.offers.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.offers, key = { it.id }) { offer ->
                        Card(
                            modifier = Modifier
                                .width(300.dp)
                                .height(155.dp)
                                .clickable {
                                    offer.productId?.let { pid ->
                                        state.products.find { it.id == pid }?.let(onOpenProduct)
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, WamdaBorder)
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = NetworkClient.resolveMediaUrl(offer.image),
                                    contentDescription = offer.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, WamdaBg.copy(alpha = 0.85f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = offer.title.ifBlank { "عرض حصري من ومضة برو" },
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (offer.subtitle.isNotBlank()) {
                                        Text(offer.subtitle, color = WamdaCyan, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. WAMDA PRO EXCHANGE Quick Access Banner
        if (searchQuery.isBlank() && state.exchangeData?.config?.serviceEnabled == true) {
            item {
                val cfg = state.exchangeData.config
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenExchange() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2229)),
                    border = BorderStroke(1.dp, WamdaEmerald.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مكتب صرافة WAMDA PRO EXCHANGE", color = WamdaEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "شراء USDT: ${Formatters.formatNumber(cfg.buyRateSDG)} ج.س  •  بيع: ${Formatters.formatNumber(cfg.sellRateSDG)} ج.س",
                                color = WamdaTextPrimary,
                                fontSize = 12.sp
                            )
                        }
                        Surface(color = WamdaEmerald, shape = RoundedCornerShape(10.dp)) {
                            Icon(
                                Icons.Default.CurrencyExchange,
                                contentDescription = "صرافة USDT",
                                tint = Color.White,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Categories Horizontal Strip
        if (searchQuery.isBlank() && state.categories.isNotEmpty()) {
            item {
                Text("الأقسام (${state.categories.size})", color = WamdaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categories, key = { it.id }) { cat ->
                        Surface(
                            color = WamdaSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WamdaBorder),
                            modifier = Modifier.clickable { onOpenCategory(cat.id) }
                        ) {
                            Text(
                                text = cat.title,
                                color = WamdaTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Best Sellers Section
        if (searchQuery.isBlank() && bestSellers.isNotEmpty()) {
            item {
                Text("الأكثر مبيعاً وطلباً 🔥", color = WamdaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bestSellers, key = { "best_${it.id}" }) { prod ->
                        ProductCard(
                            product = prod,
                            currency = state.currency,
                            isFavorite = state.favorites.contains(prod.id),
                            onToggleFavorite = { onToggleFavorite(prod.id) },
                            onClick = { onOpenProduct(prod) },
                            modifier = Modifier.width(265.dp)
                        )
                    }
                }
            }
        }

        // 7. Discounted Products Section
        if (searchQuery.isBlank() && discountedProducts.isNotEmpty()) {
            item {
                Text("عروض وخصومات حصرية 🏷️", color = WamdaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(discountedProducts, key = { "disc_${it.id}" }) { prod ->
                        ProductCard(
                            product = prod,
                            currency = state.currency,
                            isFavorite = state.favorites.contains(prod.id),
                            onToggleFavorite = { onToggleFavorite(prod.id) },
                            onClick = { onOpenProduct(prod) },
                            modifier = Modifier.width(265.dp)
                        )
                    }
                }
            }
        }

        // 8. All / Filtered Products
        item {
            Text(
                text = if (searchQuery.isBlank()) "جميع منتجات المتجر (${filteredProducts.size})" else "نتائج البحث (${filteredProducts.size})",
                color = WamdaTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.isLoading && state.products.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WamdaPrimary)
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { prod ->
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
