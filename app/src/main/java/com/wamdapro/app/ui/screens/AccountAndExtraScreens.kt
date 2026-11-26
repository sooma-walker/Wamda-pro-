package com.wamdapro.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wamdapro.app.R
import com.wamdapro.app.core.util.ImageBase64Helper
import com.wamdapro.app.data.model.ExchangeCreateOrderRequest
import com.wamdapro.app.ui.WamdaUiState
import com.wamdapro.app.ui.WamdaViewModel
import com.wamdapro.app.ui.components.CopyableInfoRow
import com.wamdapro.app.ui.components.EmptyStateCard
import com.wamdapro.app.ui.components.Formatters
import com.wamdapro.app.ui.theme.*

@Composable
fun AccountScreen(
    state: WamdaUiState,
    vm: WamdaViewModel,
    onOpenAuth: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupportChat: () -> Unit,
    onOpenExchange: () -> Unit
) {
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePwd by remember { mutableStateOf(false) }
    var showInfoModal by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.wamda_logo),
                            contentDescription = "ومضة برو",
                            modifier = Modifier.size(54.dp).clip(CircleShape).background(WamdaBg).padding(4.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = state.user?.name ?: "زائر ومضة برو",
                                color = WamdaTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (state.isLoggedIn) state.user?.email?.ifBlank { "المعرف: ${state.user?.id}" } ?: "" else "سجّل الدخول لمزامنة حسابك مع الموقع",
                                color = WamdaTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (state.isLoggedIn) {
                        state.user?.referralCode?.takeIf { it.isNotBlank() }?.let { code ->
                            CopyableInfoRow("كود الدعوة والإحالة (${state.user.referralCount} دعوة)", code)
                        }
                    } else {
                        Button(
                            onClick = onOpenAuth,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = WamdaPrimary)
                        ) { Text("تسجيل الدخول / إنشاء حساب جديد") }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountMenuTile(Icons.Default.CurrencyExchange, "صرافة USDT (WAMDA EXCHANGE)", "بيع وشراء USDT مقابل الجنيه السوداني", WamdaEmerald, onOpenExchange)
                AccountMenuTile(Icons.Default.SupportAgent, "المحادثات والدعم الفني المباشر", "تواصل فوري بالرسائل والصور مع فريق الدعم", WamdaCyan, onOpenSupportChat)
                AccountMenuTile(Icons.Default.Notifications, "مركز الإشعارات والتنبيهات", "${state.unreadNotificationsCount} إشعار غير مقروء", WamdaAmber, onOpenNotifications)
                if (state.isLoggedIn) {
                    AccountMenuTile(Icons.Default.Edit, "تعديل الملف الشخصي", "تحديث الاسم، رقم واتساب، والعملة المفضلة", WamdaPrimary) { showEditProfile = true }
                    AccountMenuTile(Icons.Default.Key, "تغيير كلمة المرور", "تحديث كلمة المرور الخاصة بحسابك", WamdaAmber) { showChangePwd = true }
                }
                AccountMenuTile(Icons.Default.Info, "عن متجر ومضة برو", "رؤيتنا وبيانات التواصل الرسمية", WamdaTextSecondary) {
                    val info = state.footerInfo
                    val text = state.customPages?.aboutStore?.ifBlank {
                        "ومضة برو | WAMDA PRO — حلول رقمية بلا حدود.

" +
                            "${info?.addressMain ?: ""}
${info?.branches ?: ""}
" +
                            "واتساب: ${info?.phone ?: "+249 90 298 0859"}
" +
                            "البريد: ${info?.email ?: "wamdaprostore@gmail.com"}
" +
                            "تيليجرام: ${info?.telegram ?: "@wamda_pro"}"
                    } ?: "ومضة برو | WAMDA PRO — حلول رقمية بلا حدود."
                    showInfoModal = "عن ومضة برو" to text
                }
                if (state.isLoggedIn) {
                    AccountMenuTile(Icons.Default.Logout, "تسجيل الخروج", "إنهاء الجلسة الحالية بأمان", WamdaError) { vm.logout() }
                }
            }
        }
    }

    if (showEditProfile && state.user != null) {
        var name by remember { mutableStateOf(state.user.name) }
        var whatsapp by remember { mutableStateOf(state.user.whatsapp) }
        var country by remember { mutableStateOf(state.user.country) }
        var prefCur by remember { mutableStateOf(state.user.preferredCurrency) }

        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = WamdaSurface,
            title = { Text("تعديل الملف الشخصي", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true)
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("رقم واتساب") }, singleLine = true)
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("الدولة") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefCur == "SDG", onClick = { prefCur = "SDG" }, label = { Text("SDG") })
                        FilterChip(selected = prefCur == "USD", onClick = { prefCur = "USD" }, label = { Text("USDT") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = { vm.updateProfile(name, whatsapp, country, prefCur) { showEditProfile = false } }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("إلغاء") } }
        )
    }

    if (showChangePwd) {
        var current by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePwd = false },
            containerColor = WamdaSurface,
            title = { Text("تغيير كلمة المرور", color = WamdaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("كلمة المرور الحالية") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    OutlinedTextField(value = newPwd, onValueChange = { newPwd = it }, label = { Text("كلمة المرور الجديدة (8+ خانات)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { vm.changePassword(current, newPwd) { showChangePwd = false } }) { Text("تحديث") }
            },
            dismissButton = { TextButton(onClick = { showChangePwd = false }) { Text("إلغاء") } }
        )
    }

    showInfoModal?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { showInfoModal = null },
            containerColor = WamdaSurface,
            title = { Text(title, color = WamdaTextPrimary) },
            text = { Text(body, color = WamdaTextSecondary, fontSize = 13.sp) },
            confirmButton = { Button(onClick = { showInfoModal = null }) { Text("حسناً") } }
        )
    }
}

@Composable
private fun AccountMenuTile(icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WamdaSurface),
        border = BorderStroke(1.dp, WamdaBorder)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = tint.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, null, tint = tint, modifier = Modifier.padding(8.dp).size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = WamdaTextSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = WamdaTextSecondary)
        }
    }
}

// ==============================================================================
// AUTH SCREEN (EMAIL LOGIN, OTP LOGIN, TELEGRAM LOGIN, REGISTER, FORGOT PWD)
// ==============================================================================
@Composable
fun AuthScreen(
    state: WamdaUiState,
    vm: WamdaViewModel,
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf("login") } // login, email_otp, telegram, register, forgot
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var telegramId by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                Spacer(Modifier.width(4.dp))
                Text("العودة للمتجر", color = WamdaCyan)
            }
        }

        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.wamda_logo),
                    contentDescription = "شعار ومضة برو",
                    modifier = Modifier.size(84.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("ومضة برو | WAMDA PRO", color = WamdaTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("حلول رقمية بلا حدود | DIGITAL WITHOUT LIMITS", color = WamdaCyan, fontSize = 11.sp)
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = mode == "login", onClick = { mode = "login"; step = 1 }, label = { Text("دخول", fontSize = 12.sp) })
                FilterChip(selected = mode == "register", onClick = { mode = "register"; step = 1 }, label = { Text("حساب جديد", fontSize = 12.sp) })
                FilterChip(selected = mode == "telegram", onClick = { mode = "telegram"; step = 1 }, label = { Text("تيليجرام", fontSize = 12.sp) })
                FilterChip(selected = mode == "email_otp", onClick = { mode = "email_otp"; step = 1 }, label = { Text("كود سريع", fontSize = 12.sp) })
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                border = BorderStroke(1.dp, WamdaBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (mode) {
                        "login" -> {
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("كلمة المرور *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                            TextButton(onClick = { mode = "forgot"; step = 1 }) { Text("نسيت كلمة المرور؟", color = WamdaAmber) }
                            Button(
                                onClick = { vm.loginWithEmail(email, password, true, onBack) },
                                enabled = !state.isSubmitting && email.isNotBlank() && password.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("تسجيل الدخول") }
                        }
                        "email_otp" -> {
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            if (step == 1) {
                                Button(
                                    onClick = { vm.sendEmailOtp(email) { step = 2 } },
                                    enabled = !state.isSubmitting && email.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("إرسال كود الدخول السريع") }
                            } else {
                                OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("رمز التحقق (6 أرقام)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(
                                    onClick = { vm.verifyEmailOtp(email, otpCode, onBack) },
                                    enabled = !state.isSubmitting && otpCode.length >= 6,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("تأكيد الكود والدخول") }
                            }
                        }
                        "telegram" -> {
                            OutlinedTextField(value = telegramId, onValueChange = { telegramId = it.filter(Char::isDigit) }, label = { Text("معرف تيليجرام الرقمي (Telegram ID)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            if (step == 1) {
                                Button(
                                    onClick = { vm.sendTelegramOtp(telegramId) { step = 2 } },
                                    enabled = !state.isSubmitting && telegramId.length >= 5,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("إرسال الرمز إلى بوت ومضة برو") }
                            } else {
                                OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("الرمز المرسل في تيليجرام") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(
                                    onClick = { vm.verifyTelegramOtp(telegramId, otpCode, onBack) },
                                    enabled = !state.isSubmitting && otpCode.length >= 6,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("تأكيد الرمز وتسجيل الدخول") }
                            }
                        }
                        "register" -> {
                            when (step) {
                                1 -> {
                                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المستخدم *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Button(
                                        onClick = { vm.registerStep1(name, email) { step = 2 } },
                                        enabled = !state.isSubmitting && name.length >= 2 && email.contains("@"),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) { Text("التالي: إرسال رمز التحقق") }
                                }
                                2 -> {
                                    OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("رمز التحقق المرسل لبريدك (6 أرقام)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Button(
                                        onClick = { vm.registerStep2(email, otpCode) { step = 3 } },
                                        enabled = !state.isSubmitting && otpCode.length >= 6,
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) { Text("تأكيد الرمز والانتقال للخطوة الأخيرة") }
                                }
                                else -> {
                                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("كلمة مرور قوية (8+ خانات) *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = referralCode, onValueChange = { referralCode = it }, label = { Text("رمز الدعوة (اختياري)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Button(
                                        onClick = { vm.registerComplete(email, password, referralCode, onBack) },
                                        enabled = !state.isSubmitting && password.length >= 8,
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) { Text("إتمام إنشاء الحساب") }
                                }
                            }
                        }
                        "forgot" -> {
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني المسجل") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            if (step == 1) {
                                Button(
                                    onClick = { vm.forgotPassword(email) { step = 2 } },
                                    enabled = !state.isSubmitting && email.contains("@"),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("إرسال كود الاسترداد") }
                            } else {
                                OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("كود الاسترداد") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("كلمة المرور الجديدة (8+ خانات)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(
                                    onClick = { vm.resetPassword(email, otpCode, password) { mode = "login"; step = 1 } },
                                    enabled = !state.isSubmitting && password.length >= 8,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("حفظ كلمة المرور الجديدة") }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==============================================================================
// NOTIFICATIONS SCREEN
// ==============================================================================
@Composable
fun NotificationsScreen(
    state: WamdaUiState,
    vm: WamdaViewModel,
    onBack: () -> Unit,
    onOpenAuth: () -> Unit
) {
    val notifications = state.user?.notifications.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                    Text("رجوع", color = WamdaCyan)
                }
                Text("مركز الإشعارات", color = WamdaTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                if (state.isLoggedIn && state.unreadNotificationsCount > 0) {
                    TextButton(onClick = { vm.markNotificationsRead("ALL") }) {
                        Text("قراءة الكل", color = WamdaEmerald, fontSize = 12.sp)
                    }
                }
            }
        }

        if (!state.isLoggedIn) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.NotificationsOff,
                    title = "سجّل دخولك لعرض الإشعارات",
                    subtitle = "تصلك هنا تحديثات الطلبات والدفع والمحفظة والعروض الحصرية.",
                    actionLabel = "تسجيل الدخول",
                    onAction = onOpenAuth
                )
            }
        } else if (notifications.isEmpty()) {
            item {
                EmptyStateCard(Icons.Default.NotificationsNone, "لا توجد إشعارات حالياً", "كل التحديثات الجديدة ستظهر هنا فور صدورها.")
            }
        } else {
            items(notifications, key = { it.id }) { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { if (!notif.read) vm.markNotificationsRead(notif.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (notif.read) WamdaSurface else WamdaSurfaceElevated),
                    border = BorderStroke(1.dp, if (notif.read) WamdaBorder else WamdaPrimary)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(notif.title, color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(notif.message, color = WamdaTextSecondary, fontSize = 12.sp)
                        Text(notif.createdAt, color = WamdaCyan, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ==============================================================================
// SUPPORT CHAT SCREEN
// ==============================================================================
@Composable
fun SupportChatScreen(
    state: WamdaUiState,
    vm: WamdaViewModel,
    onBack: () -> Unit,
    onOpenAuth: () -> Unit
) {
    val context = LocalContext.current
    var msgText by remember { mutableStateOf("") }
    var attachedImage by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) attachedImage = ImageBase64Helper.uriToDataUri(context, uri)
    }

    val messages = state.chats.firstOrNull()?.messages.orEmpty()

    Column(modifier = Modifier.fillMaxSize().background(WamdaBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(WamdaSurface).padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                Text("رجوع", color = WamdaCyan)
            }
            Text("الدعم الفني المباشر", color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            IconButton(onClick = { vm.refreshLiveSync() }) { Icon(Icons.Default.Refresh, "تحديث", tint = WamdaCyan) }
        }

        if (!state.isLoggedIn) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Default.SupportAgent,
                    title = "سجّل دخولك لبدء المحادثة",
                    subtitle = "محادثاتك مرتبطة مباشرة بنفس فريق الدعم الفني في موقع ومضة برو.",
                    actionLabel = "تسجيل الدخول",
                    onAction = onOpenAuth
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Default.Chat, "أهلاً بك في الدعم الفني", "اكتب استفسارك أو أرفق صورة وسيرد عليك فريق ومضة برو.")
                    }
                } else {
                    items(messages) { msg ->
                        val isUser = msg.sender == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (isUser) WamdaPrimary else WamdaSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(msg.text, color = Color.White, fontSize = 13.sp)
                                    Text(msg.time, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = WamdaSurface, border = BorderStroke(1.dp, WamdaBorder)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { imagePicker.launch("image/*") }) {
                        Icon(
                            Icons.Default.Image,
                            "إرفاق صورة",
                            tint = if (attachedImage != null) WamdaEmerald else WamdaCyan
                        )
                    }
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        placeholder = { Text("اكتب رسالتك...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    IconButton(
                        enabled = !state.isSubmitting && (msgText.isNotBlank() || attachedImage != null),
                        onClick = {
                            vm.sendChatMessage(msgText, null, attachedImage) {
                                msgText = ""
                                attachedImage = null
                            }
                        }
                    ) {
                        Icon(Icons.Default.Send, "إرسال", tint = WamdaPrimary)
                    }
                }
            }
        }
    }
}

// ==============================================================================
// WAMDA PRO EXCHANGE (BUY / SELL USDT)
// ==============================================================================
@Composable
fun ExchangeScreen(
    state: WamdaUiState,
    vm: WamdaViewModel,
    onBack: () -> Unit,
    onOpenAuth: () -> Unit
) {
    val context = LocalContext.current
    val exData = state.exchangeData
    val cfg = exData?.config

    var orderType by remember { mutableStateOf("BUY") }
    var usdtAmount by remember { mutableStateOf("10") }
    var receiveAddress by remember { mutableStateOf("") }
    var bankRef by remember { mutableStateOf("") }
    var proofBase64 by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) proofBase64 = ImageBase64Helper.uriToDataUri(context, uri)
    }

    val amt = usdtAmount.toDoubleOrNull() ?: 0.0
    val activeRate = if (orderType == "BUY") (cfg?.buyRateSDG ?: 0.0) else (cfg?.sellRateSDG ?: 0.0)
    val totalSdg = amt * activeRate

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WamdaBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowForward, null, tint = WamdaCyan)
                    Text("رجوع", color = WamdaCyan)
                }
                Text("مكتب صرافة WAMDA EXCHANGE", color = WamdaEmerald, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        if (cfg != null) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier.weight(1f).clickable { orderType = "BUY" },
                        colors = CardDefaults.cardColors(containerColor = if (orderType == "BUY") WamdaEmerald.copy(alpha = 0.2f) else WamdaSurface),
                        border = BorderStroke(1.dp, if (orderType == "BUY") WamdaEmerald else WamdaBorder)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("شراء USDT", color = WamdaEmerald, fontWeight = FontWeight.Bold)
                            Text("1 USDT = ${Formatters.formatNumber(cfg.buyRateSDG)} SDG", color = WamdaTextPrimary, fontSize = 12.sp)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f).clickable { orderType = "SELL" },
                        colors = CardDefaults.cardColors(containerColor = if (orderType == "SELL") WamdaAmber.copy(alpha = 0.2f) else WamdaSurface),
                        border = BorderStroke(1.dp, if (orderType == "SELL") WamdaAmber else WamdaBorder)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("بيع USDT", color = WamdaAmber, fontWeight = FontWeight.Bold)
                            Text("1 USDT = ${Formatters.formatNumber(cfg.sellRateSDG)} SDG", color = WamdaTextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WamdaSurface),
                    border = BorderStroke(1.dp, WamdaBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = usdtAmount,
                            onValueChange = { usdtAmount = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("الكمية المطلوبة (USDT)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Text("المبلغ المقابل: ${Formatters.formatNumber(totalSdg)} ج.س (SDG)", color = WamdaEmerald, fontWeight = FontWeight.Bold)

                        if (orderType == "BUY") {
                            exData.paymentMethods.firstOrNull()?.let { pm ->
                                CopyableInfoRow("حساب التحويل (${pm.name} - ${pm.holderName})", pm.accountNumber)
                            }
                            OutlinedTextField(value = receiveAddress, onValueChange = { receiveAddress = it }, label = { Text("عنوان محفظة USDT أو Binance ID للاستلام *") }, modifier = Modifier.fillMaxWidth())
                        } else {
                            exData.networks.firstOrNull()?.let { net ->
                                CopyableInfoRow("محفظة ومضة (${net.name})", net.walletAddress)
                            }
                            OutlinedTextField(value = receiveAddress, onValueChange = { receiveAddress = it }, label = { Text("رقم حسابك البنكي لاستلام الجنيه السوداني *") }, modifier = Modifier.fillMaxWidth())
                        }

                        OutlinedTextField(value = bankRef, onValueChange = { bankRef = it }, label = { Text("رقم العملية / TXID (اختياري)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (proofBase64 != null) "تم إرفاق صورة الإشعار ✅" else "إرفاق صورة إشعار التحويل *", color = WamdaCyan)
                        }

                        if (!state.isLoggedIn) {
                            Button(onClick = onOpenAuth, modifier = Modifier.fillMaxWidth()) { Text("سجّل دخولك لإرسال طلب الصرافة") }
                        } else {
                            Button(
                                enabled = !state.isSubmitting && amt > 0 && receiveAddress.isNotBlank() && proofBase64 != null,
                                onClick = {
                                    vm.createExchangeOrder(
                                        ExchangeCreateOrderRequest(
                                            orderType = orderType,
                                            usdtAmount = amt,
                                            expectedRateSDG = activeRate,
                                            paymentMethodId = exData.paymentMethods.firstOrNull()?.id,
                                            networkId = exData.networks.firstOrNull()?.id,
                                            receiveType = if (orderType == "BUY") "ADDRESS" else "SDG",
                                            receiveDetails = mapOf("target" to receiveAddress),
                                            bankRef = bankRef.ifBlank { null },
                                            proofImageBase64 = proofBase64
                                        )
                                    ) {
                                        receiveAddress = ""
                                        bankRef = ""
                                        proofBase64 = null
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WamdaEmerald)
                            ) { Text("تأكيد وإرسال طلب الصرافة", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            if (exData.myOrders.isNotEmpty()) {
                item { Text("سجل طلبات الصرافة (${exData.myOrders.size})", color = WamdaTextPrimary, fontWeight = FontWeight.Bold) }
                items(exData.myOrders, key = { it.id }) { exOrd ->
                    val (stTxt, stClr) = Formatters.orderStatusLabel(exOrd.status)
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = WamdaSurface), border = BorderStroke(1.dp, WamdaBorder)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("#${exOrd.id} • ${if (exOrd.orderType == "BUY") "شراء" else "بيع"} ${exOrd.usdtAmount} USDT", color = WamdaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${Formatters.formatNumber(exOrd.netSdg)} SDG", color = WamdaEmerald, fontSize = 12.sp)
                            }
                            Text(stTxt, color = stClr, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
