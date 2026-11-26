package com.wamdapro.app.core.network

import com.wamdapro.app.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WamdaApiService {

    @GET("api/init")
    suspend fun getInit(): Response<InitResponse>

    @GET("api/live-sync")
    suspend fun getLiveSync(): Response<LiveSyncResponse>

    // ==================== AUTH ====================
    @POST("api/auth/email-login")
    suspend fun emailLogin(@Body body: EmailLoginRequest): Response<ApiBasicResponse>

    @POST("api/auth/email-send-login-otp")
    suspend fun sendEmailLoginOtp(@Body body: EmailSendOtpRequest): Response<ApiBasicResponse>

    @POST("api/auth/email-verify-login-otp")
    suspend fun verifyEmailLoginOtp(@Body body: EmailVerifyOtpRequest): Response<ApiBasicResponse>

    @POST("api/auth/telegram-send-otp")
    suspend fun sendTelegramOtp(@Body body: TelegramSendOtpRequest): Response<ApiBasicResponse>

    @POST("api/auth/telegram-verify-otp")
    suspend fun verifyTelegramOtp(@Body body: TelegramVerifyOtpRequest): Response<ApiBasicResponse>

    @POST("api/auth/register-step1-send-otp")
    suspend fun registerStep1(@Body body: RegisterStep1Request): Response<ApiBasicResponse>

    @POST("api/auth/register-step2-verify-otp")
    suspend fun registerStep2(@Body body: RegisterStep2Request): Response<ApiBasicResponse>

    @POST("api/auth/register-complete")
    suspend fun registerComplete(@Body body: RegisterCompleteRequest): Response<ApiBasicResponse>

    @POST("api/auth/email-forgot-password")
    suspend fun forgotPassword(@Body body: EmailSendOtpRequest): Response<ApiBasicResponse>

    @POST("api/auth/email-reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): Response<ApiBasicResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiBasicResponse>

    // ==================== ACCOUNT ====================
    @POST("api/account/update-profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiBasicResponse>

    @POST("api/account/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<ApiBasicResponse>

    @POST("api/account/dismiss-welcome-bonus")
    suspend fun dismissWelcomeBonus(): Response<ApiBasicResponse>

    // ==================== ORDERS & COUPONS ====================
    @POST("api/coupons/verify")
    suspend fun verifyCoupon(@Body body: CouponVerifyRequest): Response<CouponVerifyResponse>

    @POST("api/orders/create")
    suspend fun createOrder(@Body body: CreateOrderRequest): Response<CreateOrderResponse>

    @POST("api/reviews/add")
    suspend fun addReview(@Body body: AddReviewRequest): Response<ApiBasicResponse>

    @POST("api/orders/report-or-refund")
    suspend fun reportOrRefundOrder(@Body body: OrderReportRequest): Response<ApiBasicResponse>

    // ==================== WALLET & POINTS ====================
    @POST("api/wallet/topup")
    suspend fun topupWallet(@Body body: WalletTopupRequest): Response<ApiBasicResponse>

    @POST("api/points/redeem")
    suspend fun redeemPoints(@Body body: RedeemPointsRequest): Response<ApiBasicResponse>

    // ==================== NOTIFICATIONS ====================
    @POST("api/notifications/mark-read")
    suspend fun markNotificationRead(@Body body: MarkNotifReadRequest): Response<ApiBasicResponse>

    @POST("api/notifications/save-prefs")
    suspend fun saveNotificationPrefs(@Body body: SaveNotifPrefsRequest): Response<ApiBasicResponse>

    // ==================== SUPPORT CHAT ====================
    @POST("api/chats/send")
    suspend fun sendChatMessage(@Body body: SendChatRequest): Response<ApiBasicResponse>

    // ==================== USDT EXCHANGE ====================
    @POST("api/exchange/create-order")
    suspend fun createExchangeOrder(@Body body: ExchangeCreateOrderRequest): Response<ApiBasicResponse>
}
