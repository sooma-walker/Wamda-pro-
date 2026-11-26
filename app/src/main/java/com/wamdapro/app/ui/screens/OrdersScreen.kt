package com.wamdapro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wamdapro.app.data.model.OrderDto
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.components.CopyableInfoRow
import com.wamdapro.app.ui.components.EmptyStateCard
import com.wamdapro.app.ui.components.Formatters
import com.wamdapro.app.ui.theme.*

@Composable
fun OrdersScreen(
    state: WamdaUiState,
    onRefresh: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenExchange: () -> Unit,
    onReportOrRefund: (String, String, String, () -> Unit) -> Unit
) {
    var filterTab by remember { mutableStateOf("all") }
    var selectedOrder by remember { mutableStateOf<OrderDto?>(null) }
    var reportTargetOrder by remember { mutableStateOf<OrderDto?>(null) }
    var reportType by remember { mutableStateOf("report") }
    var reportReason by remember { mutableStateOf("") }

    val filteredOrders = remember(state.orders, filterTab) {
        when (filterTab) {
            "products" -> state.orders.filter { it.productId != "TOPUP" }
            "topup" -> state.orders.filter { it.productId == "TOPUP" || it.orderCategoryType == "wallet_topup" }
            else -> state.orders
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
                Text("طلباتي ومتابعة التنفيذ", color = WamdaTextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Row {
                    TextButton(onClick = onOpenExchange) {
                        Text("الصرافة USDT", color = WamdaEmerald, fontSize = 12.sp)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, "تحديث", tint = WamdaCyan)
                    }
                }
            }

            if (state.isLoggedIn) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterTab == "all", onClick = { filterTab = "all" }, label = { Text("الكل (${state.orders.size})") })
                    FilterChip(selected = filterTab == "products", onClick = { filterTab = "products" }, label = { Text("المنتجات") })
                    FilterChip(selected = filterTab == "topup", onClick = { filterTab = "topup" }, label = { Text("الشحن والرصيد") })
                }
            }
        }

        if (!state.isLoggedIn) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Lock,
                    title = "سجّل دخولك لمتابعة طلباتك",
                    subtitle = "ستظهر هنا جميع طلباتك من الموقع والتطبيق بحالتها الحقيقية فور تسجيل الدخول.",
                    actionLabel = "تسجيل الدخول",
                    onAction = onOpenAuth
                )
            }
        } else if (filteredOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "لا توجد طلبات في هذا القسم",
                    subtitle = "عند شرائك أي منتج سيظهر رقم الطلب وتفاصيله هنا مباشرة."
                )
            }
        } else {
            items(filteredOrders, key = { it.id }) { ord ->
                val (statusText, statusColor) = Formatters.orderStatusLabel(ord.status)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedOrder = ord },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                    border = BorderStroke(1.dp, WamdaBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("طلب #${ord.id}", color = WamdaCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Surface(color = statusColor.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    statusText,
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(ord.productName, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الوسيلة: ${ord.paymentMethod}", color = WamdaTextSecondary, fontSize = 12.sp)
                            Text(
                                "${Formatters.formatNumber(ord.amount)} ${if (ord.currency == "USD") "USDT" else "ج.س"}",
                                color = WamdaEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        if (!ord.deliveredSecret.isNullOrBlank()) {
                            Surface(
                                color = WamdaEmerald.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, WamdaEmerald.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Key, null, tint = WamdaEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("بيانات التسليم جاهزة — اضغط لعرضها ونسخها", color = WamdaEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOrder?.let { ord ->
        val (statusText, _) = Formatters.orderStatusLabel(ord.status)
        AlertDialog(
            onDismissRequest = { selectedOrder = null },
            containerColor = WamdaSurface,
            title = { Text("تفاصيل الطلب #${ord.id}", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ord.productName, color = WamdaTextPrimary, fontWeight = FontWeight.Bold)
                    Text("الحالة: $statusText", color = WamdaCyan, fontSize = 13.sp)
                    Text("المبلغ: ${ord.amount} ${ord.currency}", color = WamdaEmerald, fontSize = 13.sp)
                    Text("الكمية: ${ord.quantity} • الدفع: ${ord.paymentMethod}", color = WamdaTextSecondary, fontSize = 12.sp)
                    if (ord.createdAt.isNotBlank()) Text("التاريخ: ${ord.createdAt}", color = WamdaTextSecondary, fontSize = 12.sp)

                    if (!ord.deliveredSecret.isNullOrBlank()) {
                        HorizontalDivider(color = WamdaBorder)
                        CopyableInfoRow("بيانات الاشتراك / الكود المستلم", ord.deliveredSecret)
                    }

                    if (ord.timeline.isNotEmpty()) {
                        HorizontalDivider(color = WamdaBorder)
                        Text("سجل مراحل الطلب:", color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        ord.timeline.forEach { step ->
                            Text("• ${step.note} (${step.time})", color = WamdaTextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        reportTargetOrder = ord
                        selectedOrder = null
                    }) { Text("بلاغ / استرداد", color = WamdaAmber) }
                    Button(onClick = { selectedOrder = null }) { Text("إغلاق") }
                }
            }
        )
    }

    reportTargetOrder?.let { ord ->
        AlertDialog(
            onDismissRequest = { reportTargetOrder = null },
            containerColor = WamdaSurface,
            title = { Text("رفع بلاغ أو استرداد للطلب #${ord.id}", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = reportType == "report", onClick = { reportType = "report" }, label = { Text("بلاغ مشكلة") })
                        FilterChip(selected = reportType == "refund", onClick = { reportType = "refund" }, label = { Text("طلب استرداد") })
                    }
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("اشرح السبب بالتفصيل") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (reportReason.isNotBlank()) {
                        onReportOrRefund(ord.id, reportType, reportReason) {
                            reportTargetOrder = null
                            reportReason = ""
                        }
                    }
                }) { Text("إرسال") }
            },
            dismissButton = { TextButton(onClick = { reportTargetOrder = null }) { Text("إلغاء") } }
        )
    }
}
