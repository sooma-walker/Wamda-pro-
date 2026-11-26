package com.wamdapro.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wamdapro.app.BuildConfig
import com.wamdapro.app.WamdaApplication
import com.wamdapro.app.core.util.NotificationHelper
import com.wamdapro.app.data.model.*
import com.wamdapro.app.data.repository.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources

data class WamdaUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val currency: String = "SDG",
    val exchangeRate: Double = 2650.0,
    val publicStats: PublicStats? = null,
    val footerInfo: FooterInfo? = null,
    val customPages: CustomPages? = null,
    val rewardSettings: RewardSettings? = null,
    val categories: List<CategoryDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    val offers: List<OfferDto> = emptyList(),
    val paymentMethods: List<PaymentMethodDto> = emptyList(),
    val user: UserProfileDto? = null,
    val orders: List<OrderDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList(),
    val reports: List<OrderReportDto> = emptyList(),
    val chats: List<SupportChatDto> = emptyList(),
    val exchangeData: ExchangeDataDto? = null,
    val favorites: Set<String> = emptySet(),
    val cart: List<CartItemLocal> = emptyList(),
    val appliedCoupon: CouponDto? = null
) {
    val isLoggedIn: Boolean get() = user != null
    val unreadNotificationsCount: Int get() = user?.notifications?.count { !it.read } ?: 0
    val cartCount: Int get() = cart.sumOf { it.quantity }
}

class WamdaViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as WamdaApplication
    private val repo = app.repository
    private val sessionManager = app.sessionManager

    private val _uiState = MutableStateFlow(
        WamdaUiState(
            currency = sessionManager.getCurrency(),
            favorites = sessionManager.getFavorites()
        )
    )
    val uiState: StateFlow<WamdaUiState> = _uiState.asStateFlow()

    private var eventSource: EventSource? = null
    private var pollingJob: Job? = null

    init {
        loadInitialData()
        startLiveStream()
        startPeriodicSync()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun setCurrency(currency: String) {
        val norm = if (currency == "USD") "USD" else "SDG"
        sessionManager.saveCurrency(norm)
        _uiState.update { it.copy(currency = norm) }
    }

    fun toggleFavorite(productId: String) {
        val updated = sessionManager.toggleFavorite(productId)
        _uiState.update { it.copy(favorites = updated) }
    }

    fun loadInitialData(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (silent) it.copy(isRefreshing = true) else it.copy(isLoading = true, errorMessage = null)
            }
            when (val res = repo.fetchInit()) {
                is ApiResult.Success -> {
                    val data = res.data
                    if (data.ok) {
                        checkAndPushNewNotifications(data.user?.notifications.orEmpty())
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                exchangeRate = data.exchangeRate,
                                publicStats = data.publicStats,
                                footerInfo = data.footerInfo,
                                customPages = data.customPages,
                                rewardSettings = data.rewardSettings,
                                categories = data.categories,
                                products = data.products,
                                offers = data.offers,
                                paymentMethods = data.paymentMethods,
                                user = data.user,
                                orders = data.orders,
                                transactions = data.transactions,
                                reports = data.reports,
                                chats = data.chats,
                                exchangeData = data.exchangeData
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(isLoading = false, isRefreshing = false, errorMessage = data.error ?: "تعذر تحميل بيانات المتجر.")
                        }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun refreshLiveSync() {
        viewModelScope.launch {
            when (val res = repo.fetchLiveSync()) {
                is ApiResult.Success -> {
                    val d = res.data
                    if (d.ok) {
                        checkAndPushNewNotifications(d.user?.notifications.orEmpty())
                        _uiState.update { cur ->
                            cur.copy(
                                exchangeRate = d.exchangeRate,
                                user = d.user ?: cur.user,
                                orders = if (d.user != null) d.orders else cur.orders,
                                chats = if (d.user != null) d.chats else cur.chats,
                                reports = if (d.user != null) d.reports else cur.reports,
                                exchangeData = d.exchangeData ?: cur.exchangeData
                            )
                        }
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    private fun startLiveStream() {
        try {
            val request = Request.Builder()
                .url("${BuildConfig.API_BASE_URL.trimEnd('/')}/api/live-stream")
                .header("Accept", "text/event-stream")
                .build()
            val factory = EventSources.createFactory(app.okHttpClient)
            eventSource = factory.newEventSource(request, object : EventSourceListener() {
                override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                    if (data.contains("catalog") || data.contains("products") || data.contains("offers")) {
                        loadInitialData(silent = true)
                    } else if (data.contains("orders") || data.contains("wallet") || data.contains("chats") || data.contains("notifications") || data.contains("exchange")) {
                        refreshLiveSync()
                    }
                }
            })
        } catch (_: Exception) {
        }
    }

    private fun startPeriodicSync() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(45_000L)
                if (sessionManager.isLoggedIn()) {
                    refreshLiveSync()
                }
            }
        }
    }

    private fun checkAndPushNewNotifications(notifications: List<NotificationDto>) {
        val latestUnread = notifications.firstOrNull { !it.read } ?: return
        val lastKnown = sessionManager.getLastNotifiedId()
        if (latestUnread.id.isNotBlank() && latestUnread.id != lastKnown) {
            sessionManager.saveLastNotifiedId(latestUnread.id)
            if (lastKnown != null) {
                NotificationHelper.showNotification(
                    app,
                    latestUnread.id.hashCode(),
                    latestUnread.title,
                    latestUnread.message
                )
            }
        }
    }

    // ==================== CART ====================
    fun addToCart(product: ProductDto, variant: ProductVariantDto?, quantity: Int, inputs: Map<String, String>) {
        _uiState.update { state ->
            val newItem = CartItemLocal(product, variant, quantity.coerceIn(1, 20), inputs)
            state.copy(
                cart = state.cart + newItem,
                successMessage = "تمت إضافة ${product.title} إلى السلة."
            )
        }
    }

    fun removeFromCart(index: Int) {
        _uiState.update { state ->
            if (index !in state.cart.indices) return@update state
            val updated = state.cart.toMutableList().apply { removeAt(index) }
            state.copy(cart = updated, appliedCoupon = if (updated.isEmpty()) null else state.appliedCoupon)
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cart = emptyList(), appliedCoupon = null) }
    }

    // ==================== AUTH ACTIONS ====================
    fun loginWithEmail(email: String, password: String, rememberMe: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.loginWithEmail(email, password, rememberMe)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم تسجيل الدخول بنجاح.") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "فشل تسجيل الدخول.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun sendEmailOtp(email: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.sendEmailLoginOtp(email)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال رمز الدخول لبريدك.") }
                        onSent()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إرسال الرمز.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun verifyEmailOtp(email: String, code: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.verifyEmailLoginOtp(email, code)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم تسجيل الدخول بنجاح.") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "الرمز غير صحيح.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun sendTelegramOtp(telegramId: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.sendTelegramOtp(telegramId)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال رمز التحقق عبر بوت تيليجرام.") }
                        onSent()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تأكد من مراسلة البوت أولاً.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun verifyTelegramOtp(telegramId: String, code: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.verifyTelegramOtp(telegramId, code)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم ربط حساب تيليجرام والدخول بنجاح.") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "رمز غير صحيح.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun registerStep1(name: String, email: String, onNext: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.registerStep1(name, email)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال رمز التحقق.") }
                        onNext()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر بدء التسجيل.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun registerStep2(email: String, code: String, onNext: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.registerStep2(email, code)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم التحقق من البريد بنجاح.") }
                        onNext()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "رمز غير صحيح.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun registerComplete(email: String, password: String, referralCode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.registerComplete(email, password, referralCode, _uiState.value.currency)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم إنشاء حسابك في ومضة برو بنجاح!") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إكمال التسجيل.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun forgotPassword(email: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.forgotPassword(email)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال كود الاسترداد.") }
                        onSent()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "البريد غير مسجل.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun resetPassword(email: String, code: String, newPassword: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.resetPassword(email, code, newPassword)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "تم تحديث كلمة المرور بنجاح.") }
                        onDone()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر تغيير كلمة المرور.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _uiState.update {
                it.copy(
                    user = null,
                    orders = emptyList(),
                    transactions = emptyList(),
                    reports = emptyList(),
                    chats = emptyList(),
                    successMessage = "تم تسجيل الخروج بأمان."
                )
            }
            loadInitialData(silent = true)
        }
    }

    // ==================== ORDER, WALLET, CHAT, PROFILE, EXCHANGE ====================
    fun verifyCoupon(code: String) {
        val state = _uiState.value
        val itemsReq = state.cart.map {
            OrderItemRequest(it.product.id, it.variant?.id, it.variant?.name, it.quantity, it.inputs)
        }
        val subtotalUsd = state.cart.sumOf { it.unitPriceUSD * it.quantity }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.verifyCoupon(code.trim().uppercase(), subtotalUsd, itemsReq)) {
                is ApiResult.Success -> {
                    if (res.data.ok && res.data.coupon != null) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                appliedCoupon = res.data.coupon,
                                successMessage = res.data.message ?: "تم تطبيق كود الخصم!"
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "الكود غير صالح.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun submitOrder(paymentMethod: String, proofBase64: String?, onOrderCreated: (String) -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting || state.cart.isEmpty()) return
        val req = CreateOrderRequest(
            items = state.cart.map {
                OrderItemRequest(it.product.id, it.variant?.id, it.variant?.name, it.quantity, it.inputs)
            },
            paymentMethod = paymentMethod,
            currency = state.currency,
            proofImageBase64 = proofBase64,
            couponCode = state.appliedCoupon?.code
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.createOrder(req)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        val firstId = res.data.orders.firstOrNull()?.id ?: ""
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                cart = emptyList(),
                                appliedCoupon = null,
                                successMessage = res.data.message ?: "تم إنشاء طلبك بنجاح!"
                            )
                        }
                        loadInitialData(silent = true)
                        onOrderCreated(firstId)
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إنشاء الطلب.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun submitWalletTopup(amount: Double, currency: String, method: String, proofBase64: String, onSuccess: () -> Unit) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.topupWallet(WalletTopupRequest(amount, currency, method, proofBase64))) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال طلب شحن المحفظة للمراجعة.") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إرسال طلب الشحن.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun redeemPoints(currency: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.redeemPoints(currency)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم استبدال النقاط بنجاح!") }
                        loadInitialData(silent = true)
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "لا توجد نقاط كافية.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun updateProfile(name: String, whatsapp: String, country: String, preferredCurrency: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.updateProfile(name, whatsapp, country, preferredCurrency)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        setCurrency(preferredCurrency)
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم تحديث الملف الشخصي.") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر حفظ التغييرات.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun changePassword(current: String, newPwd: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.changePassword(current, newPwd)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم تغيير كلمة المرور بنجاح.") }
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "كلمة المرور الحالية غير صحيحة.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun markNotificationsRead(notifId: String = "ALL") {
        viewModelScope.launch {
            repo.markNotificationRead(notifId)
            refreshLiveSync()
        }
    }

    fun saveNotificationPrefs(offers: Boolean, referrals: Boolean) {
        viewModelScope.launch {
            when (val res = repo.saveNotificationPrefs(offers, referrals)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(successMessage = res.data.message ?: "تم حفظ تفضيلات الإشعارات.") }
                    refreshLiveSync()
                }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun sendChatMessage(text: String, orderId: String?, imageBase64: String?, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.sendChatMessage(text, orderId, imageBase64)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false) }
                        refreshLiveSync()
                        onSent()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إرسال الرسالة.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun addProductReview(productId: String, rating: Int, comment: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.addReview(productId, rating, comment)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = "شكراً لتقييمك!") }
                        loadInitialData(silent = true)
                        onDone()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إضافة التقييم.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun reportOrRefund(orderId: String, type: String, reason: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.reportOrRefundOrder(orderId, type, reason)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إرسال طلبك للإدارة.") }
                        refreshLiveSync()
                        onDone()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إرسال البلاغ.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    fun createExchangeOrder(req: ExchangeCreateOrderRequest, onSuccess: () -> Unit) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repo.createExchangeOrder(req)) {
                is ApiResult.Success -> {
                    if (res.data.ok) {
                        _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message ?: "تم إنشاء طلب الصرافة بنجاح!") }
                        loadInitialData(silent = true)
                        onSuccess()
                    } else {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = res.data.error ?: "تعذر إنشاء طلب الصرافة.") }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
            }
        }
    }

    override fun onCleared() {
        eventSource?.cancel()
        pollingJob?.cancel()
        super.onCleared()
    }
}
