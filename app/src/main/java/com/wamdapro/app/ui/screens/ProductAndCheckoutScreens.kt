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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wamdapro.app.core.network.NetworkClient
import com.wamdapro.app.core.util.ImageBase64Helper
import com.wamdapro.app.data.model.ProductDto
import com.wamdapro.app.data.model.ProductVariantDto
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.components.CopyableInfoRow
import com.wamdapro.app.ui.components.EmptyStateCard
import com.wamdapro.app.ui.components.Formatters
import com.wamdapro.app.ui.theme.*

@Composable
fun ProductDetailScreen(
    product: ProductDto,
    state: WamdaUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (ProductVariantDto?, Int, Map<String, String>) -> Unit,
    onBuyNow: (ProductVariantDto?, Int, Map<String, String>) -> Unit,
    onSubmitReview: (Int, String, () -> Unit) -> Unit
) {
    var selectedVariant by remember(product.id) { mutableStateOf(product.variants.firstOrNull()) }
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    val inputsMap = remember(product.id) { mutableStateMapOf<String, String>() }
    var inputError by remember { mutableStateOf<String?>(null) }

    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }

    val unitSdg = selectedVariant?.priceSDG ?: product.priceSDG
    val unitUsd = selectedVariant?.priceUSD ?: product.priceUSD
    val isFav = state.favorites.contains(product.id)

    fun validateInputs(): Boolean {
        for (req in product.requirements) {
            if (inputsMap[req].isNullOrBlank()) {
                inputError = "يرجى إدخال: $req"
                return false
            }
        }
        inputError = null
        return true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                    Spacer(Modifier.width(4.dp))
                    Text("رجوع", color = WamdaCyan)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        "المفضلة",
                        tint = if (isFav) WamdaError else WamdaTextPrimary
                    )
                }
            }
        }

        item {
            val imgUrl = NetworkClient.resolveMediaUrl(product.image)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                if (imgUrl.isNotBlank()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(product.categoryName, color = WamdaCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(product.title, color = WamdaTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = Formatters.formatPrice(unitSdg * quantity, unitUsd * quantity, state.currency),
                            color = WamdaEmerald,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            color = if (product.inStock) WamdaEmerald.copy(alpha = 0.2f) else WamdaError.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (product.inStock) "متوفر" else "غير متوفر",
                                color = if (product.inStock) WamdaEmerald else WamdaError,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (product.duration.isNotBlank()) {
                        Text("المدة: ${product.duration}", color = WamdaTextSecondary, fontSize = 13.sp)
                    }
                    Text("الضمان: ${product.warranty}", color = WamdaTextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Variants / Options selector
        if (product.variants.isNotEmpty()) {
            item {
                Text("اختر الباقة / الخيار:", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.variants.forEach { variant ->
                        val isSelected = selectedVariant?.id == variant.id
                        Surface(
                            color = if (isSelected) WamdaPrimary.copy(alpha = 0.18f) else WamdaSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSelected) WamdaPrimary else WamdaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedVariant = variant }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(variant.name, color = WamdaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    Formatters.formatPrice(variant.priceSDG, variant.priceUSD, state.currency),
                                    color = WamdaEmerald,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Required Customer Inputs for this product
        if (product.requirements.isNotEmpty()) {
            item {
                Text("البيانات المطلوبة لتنفيذ الطلب:", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    product.requirements.forEach { reqLabel ->
                        OutlinedTextField(
                            value = inputsMap[reqLabel] ?: "",
                            onValueChange = { inputsMap[reqLabel] = it; inputError = null },
                            label = { Text(reqLabel) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    inputError?.let { Text(it, color = WamdaError, fontSize = 12.sp) }
                }
            }
        }

        // Quantity & Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الكمية:", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedIconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Default.Remove, "تقليل")
                    }
                    Text("$quantity", color = WamdaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    OutlinedIconButton(onClick = { if (quantity < 20) quantity++ }) {
                        Icon(Icons.Default.Add, "زيادة")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { if (validateInputs()) onBuyNow(selectedVariant, quantity, inputsMap.toMap()) },
                    enabled = product.inStock,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                ) {
                    Text("شراء الآن", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { if (validateInputs()) onAddToCart(selectedVariant, quantity, inputsMap.toMap()) },
                    enabled = product.inStock,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إضافة للسلة", color = WamdaCyan)
                }
            }
        }

        // Full Description & Instructions
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تفاصيل المنتج", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(product.description, color = WamdaTextSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                    HorizontalDivider(color = WamdaBorder)
                    Text("طريقة الاستخدام والتسليم", color = WamdaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(product.usageInstructions, color = WamdaTextSecondary, fontSize = 13.sp)
                }
            }
        }

        // Reviews Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تقييمات العملاء (${product.reviewsCount})", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (state.isLoggedIn) {
                    TextButton(onClick = { showReviewDialog = true }) {
                        Text("إضافة تقييم ⭐", color = WamdaAmber)
                    }
                }
            }
        }

        items(product.reviews) { rev ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rev.userName, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("⭐ ${rev.rating}/5", color = WamdaAmber, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(rev.comment, color = WamdaTextSecondary, fontSize = 12.sp)
                }
            }
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = WamdaSurface,
            title = { Text("تقييم المنتج", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { reviewRating = star }) {
                                Icon(
                                    Icons.Default.Star,
                                    null,
                                    tint = if (star <= reviewRating) WamdaAmber else WamdaTextSecondary
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("اكتب تجربتك مع المنتج") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (reviewComment.isNotBlank()) {
                        onSubmitReview(reviewRating, reviewComment) { showReviewDialog = false; reviewComment = "" }
                    }
                }) { Text("إرسال") }
            },
            dismissButton = { TextButton(onClick = { showReviewDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
fun CheckoutScreen(
    state: WamdaUiState,
    onBack: () -> Unit,
    onOpenAuth: () -> Unit,
    onRemoveCartItem: (Int) -> Unit,
    onVerifyCoupon: (String) -> Unit,
    onSubmitOrder: (String, String?, (String) -> Unit) -> Unit,
    onOrderSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    var couponCode by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("WALLET") }
    var proofImageBase64 by remember { mutableStateOf<String?>(null) }
    var proofSelectedLabel by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            proofImageBase64 = ImageBase64Helper.uriToDataUri(context, uri)
            proofSelectedLabel = if (proofImageBase64 != null) "تم إرفاق صورة إشعار الدفع بنجاح ✅" else "تعذر قراءة الصورة"
        }
    }

    val matchingMethods = remember(state.paymentMethods, state.currency) {
        state.paymentMethods.filter { it.currency == state.currency }
    }
    val subtotalSdg = state.cart.sumOf { it.unitPriceSDG * it.quantity }
    val subtotalUsd = state.cart.sumOf { it.unitPriceUSD * it.quantity }
    val discountFactor = state.appliedCoupon?.let { 1.0 - (it.percent / 100.0) } ?: 1.0
    val finalSdg = subtotalSdg * discountFactor
    val finalUsd = subtotalUsd * discountFactor

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                    Spacer(Modifier.width(4.dp))
                    Text("رجوع", color = WamdaCyan)
                }
                Spacer(Modifier.width(8.dp))
                Text("سلة التسوق وإتمام الدفع", color = WamdaTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (state.cart.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = "السلة فارغة حالياً",
                    subtitle = "أضف المنتجات التي ترغب بشرائها من المتجر.",
                    actionLabel = "تصفح المنتجات",
                    onAction = onBack
                )
            }
        } else {
            itemsIndexed(state.cart) { index, item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                    border = BorderStroke(1.dp, WamdaBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.title, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            item.variant?.let { Text(it.name, color = WamdaCyan, fontSize = 12.sp) }
                            Text("الكمية: ${item.quantity}", color = WamdaTextSecondary, fontSize = 12.sp)
                            Text(
                                Formatters.formatPrice(item.unitPriceSDG * item.quantity, item.unitPriceUSD * item.quantity, state.currency),
                                color = WamdaEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        IconButton(onClick = { onRemoveCartItem(index) }) {
                            Icon(Icons.Default.Delete, "حذف", tint = WamdaError)
                        }
                    }
                }
            }

            // Coupon Box
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = couponCode,
                        onValueChange = { couponCode = it },
                        label = { Text("كود خصم (اختياري)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = { if (couponCode.isNotBlank()) onVerifyCoupon(couponCode) },
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("تطبيق") }
                }
                state.appliedCoupon?.let {
                    Text("تم تفعيل الكود ${it.code} بخصم ${it.percent.toInt()}% ✅", color = WamdaEmerald, fontSize = 12.sp)
                }
            }

            // Payment Method Selection
            item {
                Text("اختر وسيلة الدفع (${state.currency}):", color = WamdaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                Surface(
                    color = if (selectedPaymentMethod == "WALLET") WamdaPrimary.copy(alpha = 0.18f) else WamdaSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (selectedPaymentMethod == "WALLET") WamdaPrimary else WamdaBorder),
                    modifier = Modifier.fillMaxWidth().clickable { selectedPaymentMethod = "WALLET" }
                ) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("الدفع عبر رصيد المحفظة ⚡", color = WamdaTextPrimary, fontWeight = FontWeight.Bold)
                            Text(
                                "رصيدك الحالي: ${Formatters.formatPrice(state.user?.balanceSDG ?: 0.0, state.user?.balanceUSD ?: 0.0, state.currency)}",
                                color = WamdaEmerald,
                                fontSize = 12.sp
                            )
                        }
                        RadioButton(selected = selectedPaymentMethod == "WALLET", onClick = { selectedPaymentMethod = "WALLET" })
                    }
                }

                Spacer(Modifier.height(8.dp))
                matchingMethods.forEach { pm ->
                    val active = selectedPaymentMethod == pm.name
                    Surface(
                        color = if (active) WamdaPrimary.copy(alpha = 0.18f) else WamdaSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (active) WamdaPrimary else WamdaBorder),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { selectedPaymentMethod = pm.name }
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(pm.label, color = WamdaTextPrimary, fontWeight = FontWeight.Bold)
                                RadioButton(selected = active, onClick = { selectedPaymentMethod = pm.name })
                            }
                            if (active) {
                                if (pm.holder.isNotBlank()) CopyableInfoRow("اسم المستفيد", pm.holder)
                                if (pm.rawAccount.isNotBlank()) CopyableInfoRow("رقم الحساب / المحفظة", pm.rawAccount)
                                if (pm.instructions.isNotBlank()) Text(pm.instructions, color = WamdaTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }

                if (selectedPaymentMethod != "WALLET") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.UploadFile, null, tint = WamdaCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(proofSelectedLabel ?: "إرفاق صورة إشعار الدفع والتحويل *", color = WamdaCyan)
                    }
                }
            }

            // Final Summary & Submit
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WamdaSurfaceElevated),
                    border = BorderStroke(1.dp, WamdaBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("المبلغ النهائي المطلوب:", color = WamdaTextSecondary)
                            Text(
                                Formatters.formatPrice(finalSdg, finalUsd, state.currency),
                                color = WamdaEmerald,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (!state.isLoggedIn) {
                            Button(
                                onClick = onOpenAuth,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                            ) { Text("سجّل دخولك لإتمام الطلب") }
                        } else {
                            Button(
                                onClick = { onSubmitOrder(selectedPaymentMethod, proofImageBase64, onOrderSuccess) },
                                enabled = !state.isSubmitting && (selectedPaymentMethod == "WALLET" || proofImageBase64 != null),
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                            ) {
                                if (state.isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("تأكيد وإرسال الطلب", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
