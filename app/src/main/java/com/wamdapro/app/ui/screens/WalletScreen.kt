package com.wamdapro.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wamdapro.app.core.util.ImageBase64Helper
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.components.CopyableInfoRow
import com.wamdapro.app.ui.components.EmptyStateCard
import com.wamdapro.app.ui.components.Formatters
import com.wamdapro.app.ui.theme.*
import java.util.Locale

@Composable
fun WalletScreen(
    state: WamdaUiState,
    onRefresh: () -> Unit,
    onOpenAuth: () -> Unit,
    onRedeemPoints: (String) -> Unit,
    onSubmitTopup: (Double, String, String, String, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showTopupDialog by remember { mutableStateOf(false) }
    var showRedeemDialog by remember { mutableStateOf(false) }

    var topupCurrency by remember { mutableStateOf("SDG") }
    var topupAmount by remember { mutableStateOf("") }
    var selectedMethodName by remember { mutableStateOf("") }
    var topupProofBase64 by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            topupProofBase64 = ImageBase64Helper.uriToDataUri(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("محفظتي ونقاط المكافآت", color = WamdaTextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "تحديث", tint = WamdaCyan) }
            }
        }

        if (!state.isLoggedIn) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = "سجّل دخولك لعرض محفظتك",
                    subtitle = "رصيدك بالجنيه السوداني والدولار وسجل معاملاتك مشترك بالكامل مع الموقع.",
                    actionLabel = "تسجيل الدخول",
                    onAction = onOpenAuth
                )
            }
        } else {
            val u = state.user!!

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                    border = BorderStroke(1.dp, WamdaBorder)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("الرصيد بالجنيه السوداني (SDG)", color = WamdaTextSecondary, fontSize = 12.sp)
                        Text(
                            "${Formatters.formatNumber(u.balanceSDG)} ج.س",
                            color = WamdaEmerald,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (u.bonusBalanceSDG > 0) {
                            Text(
                                "يشمل ${Formatters.formatNumber(u.bonusBalanceSDG)} ج.س رصيد ترحيبي • المشحون: ${Formatters.formatNumber(u.depositedBalanceSDG)} ج.س",
                                color = WamdaCyan,
                                fontSize = 11.sp
                            )
                        }

                        HorizontalDivider(color = WamdaBorder)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("الرصيد الداخلي (USDT)", color = WamdaTextSecondary, fontSize = 11.sp)
                                Text(
                                    String.format(Locale.US, "%.2f USDT", u.balanceUSD),
                                    color = WamdaTextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("رصيد النقاط", color = WamdaTextSecondary, fontSize = 11.sp)
                                Text(
                                    "${u.points.toInt()} نقطة",
                                    color = WamdaAmber,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showTopupDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                            ) {
                                Icon(Icons.Default.AddCard, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("شحن المحفظة")
                            }
                            OutlinedButton(
                                onClick = { showRedeemDialog = true },
                                enabled = u.points > 0,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Stars, null, tint = WamdaAmber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("استبدال النقاط", color = WamdaAmber)
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.VerifiedUser, null, tint = WamdaEmerald, modifier = Modifier.size(18.dp))
                    Text("السجل المالي المحاسبي المشفر (SHA-256)", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (state.transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.History,
                        title = "لا توجد معاملات مالية بعد",
                        subtitle = "ستظهر هنا جميع عمليات الإيداع والشراء والاستبدال تلقائياً."
                    )
                }
            } else {
                items(state.transactions) { tx ->
                    val isCredit = tx.amount >= 0
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                        border = BorderStroke(1.dp, WamdaBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.desc ?: tx.descr ?: tx.type, color = WamdaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(tx.time, color = WamdaTextSecondary, fontSize = 11.sp)
                            }
                            Text(
                                text = "${if (isCredit) "+" else ""}${tx.amount} ${tx.currency}",
                                color = if (isCredit) WamdaEmerald else WamdaError,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRedeemDialog) {
        AlertDialog(
            onDismissRequest = { showRedeemDialog = false },
            containerColor = WamdaSurface,
            title = { Text("استبدال النقاط برصيد", color = WamdaTextPrimary) },
            text = { Text("اختر العملة التي ترغب بتحويل نقاطك إليها داخل محفظة ومضة برو:", color = WamdaTextSecondary) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onRedeemPoints("SDG"); showRedeemDialog = false }) { Text("جنيه SDG") }
                    Button(onClick = { onRedeemPoints("USD"); showRedeemDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = WamdaEmerald)) { Text("دولار USDT") }
                }
            },
            dismissButton = { TextButton(onClick = { showRedeemDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showTopupDialog) {
        val methods = state.paymentMethods.filter { it.currency == topupCurrency }
        val activeMethod = methods.find { it.name == selectedMethodName } ?: methods.firstOrNull()

        AlertDialog(
            onDismissRequest = { showTopupDialog = false },
            containerColor = WamdaSurface,
            title = { Text("شحن رصيد المحفظة", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = topupCurrency == "SDG", onClick = { topupCurrency = "SDG"; selectedMethodName = "" }, label = { Text("SDG جنيه") })
                        FilterChip(selected = topupCurrency == "USD", onClick = { topupCurrency = "USD"; selectedMethodName = "" }, label = { Text("USDT دولار") })
                    }
                    OutlinedTextField(
                        value = topupAmount,
                        onValueChange = { topupAmount = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("المبلغ المراد شحنه ($topupCurrency)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    methods.forEach { pm ->
                        val sel = activeMethod?.id == pm.id
                        Surface(
                            color = if (sel) WamdaPrimary.copy(alpha = 0.2f) else WamdaBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (sel) WamdaPrimary else WamdaBorder),
                            modifier = Modifier.fillMaxWidth().clickable { selectedMethodName = pm.name }
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Text(pm.label, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                if (sel && pm.rawAccount.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    CopyableInfoRow("رقم الحساب", pm.rawAccount)
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (topupProofBase64 != null) "تم إرفاق الإشعار ✅" else "إرفاق صورة إشعار التحويل *", color = WamdaCyan)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !state.isSubmitting && (topupAmount.toDoubleOrNull() ?: 0.0) > 0 && topupProofBase64 != null,
                    onClick = {
                        val amt = topupAmount.toDoubleOrNull() ?: return@Button
                        val proof = topupProofBase64 ?: return@Button
                        onSubmitTopup(amt, topupCurrency, activeMethod?.name ?: "تحويل بنكي", proof) {
                            showTopupDialog = false
                            topupAmount = ""
                            topupProofBase64 = null
                        }
                    }
                ) { Text("إرسال طلب الشحن") }
            },
            dismissButton = { TextButton(onClick = { showTopupDialog = false }) { Text("إلغاء") } }
        )
    }
}
