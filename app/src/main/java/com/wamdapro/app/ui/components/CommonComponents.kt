package com.wamdapro.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wamdapro.app.core.network.NetworkClient
import com.wamdapro.app.data.model.ProductDto
import com.wamdapro.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

object Formatters {
    fun formatPrice(amountSdg: Double, amountUsd: Double, currency: String): String {
        return if (currency == "USD") {
            String.format(Locale.US, "%.2f USDT", amountUsd)
        } else {
            val nf = NumberFormat.getNumberInstance(Locale.US)
            "${nf.format(amountSdg.toLong())} ج.س"
        }
    }

    fun formatNumber(value: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return nf.format(value.toLong())
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "تم نسخ $label", Toast.LENGTH_SHORT).show()
    }

    fun orderStatusLabel(status: String): Pair<String, Color> {
        return when (status.lowercase()) {
            "completed", "delivered" -> "مكتمل" to WamdaEmerald
            "in_progress", "processing", "paid" -> "قيد التنفيذ" to WamdaPrimary
            "pending", "new", "under_review" -> "قيد المراجعة" to WamdaAmber
            "cancelled", "rejected", "failed" -> "ملغى / مرفوض" to WamdaError
            else -> status to WamdaTextSecondary
        }
    }
}

@Composable
fun CurrencyToggleRow(
    selectedCurrency: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(WamdaBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf("SDG" to "🇸🇩 SDG", "USD" to "💵 USDT").forEach { (code, label) ->
            val active = selectedCurrency == code
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) WamdaPrimary else Color.Transparent)
                    .clickable { onSelect(code) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = label,
                    color = if (active) Color.White else WamdaTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductDto,
    currency: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WamdaSurface),
        border = BorderStroke(1.dp, WamdaBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A2A4A), Color(0xFF0E172A))
                        )
                    )
            ) {
                val imgUrl = NetworkClient.resolveMediaUrl(product.image)
                if (imgUrl.isNotBlank()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = WamdaPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                // Category badge
                Surface(
                    color = WamdaBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = product.categoryName,
                        color = WamdaTextPrimary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Discount or availability badge
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (product.discountPercent > 0) {
                        Surface(color = WamdaError, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "خصم ${product.discountPercent.toInt()}%",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Surface(
                        color = if (product.inStock) WamdaEmerald.copy(alpha = 0.9f) else WamdaError.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (!product.inStock) "غير متوفر" else if (product.deliveryType == "ready") "تسليم فوري ⚡" else "متوفر",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WamdaBg.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFavorite) WamdaError else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = WamdaAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${product.avgRating}", color = WamdaAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("المبيعات: ${product.salesCount}", color = WamdaTextSecondary, fontSize = 11.sp)
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = product.title,
                    color = WamdaTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))
                Text(
                    text = product.description,
                    color = WamdaTextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (product.discountPercent > 0) {
                            Text(
                                text = Formatters.formatPrice(product.originalPriceSDG, product.originalPriceUSD, currency),
                                color = WamdaTextSecondary,
                                fontSize = 11.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = Formatters.formatPrice(product.priceSDG, product.priceUSD, currency),
                            color = WamdaEmerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Button(
                        onClick = onClick,
                        enabled = product.inStock,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                    ) {
                        Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("شراء", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CopyableInfoRow(label: String, value: String) {
    val context = LocalContext.current
    Surface(
        color = WamdaBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, WamdaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = WamdaTextSecondary, fontSize = 11.sp)
                Text(value, color = WamdaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { Formatters.copyToClipboard(context, label, value) }) {
                Icon(Icons.Default.ContentCopy, null, tint = WamdaCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("نسخ", color = WamdaCyan, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun EmptyStateCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WamdaSurface),
        border = BorderStroke(1.dp, WamdaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = WamdaPrimary, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, color = WamdaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = WamdaTextSecondary, fontSize = 13.sp)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)) {
                    Text(actionLabel)
                }
            }
        }
    }
}
